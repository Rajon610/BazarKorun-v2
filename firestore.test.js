const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";
const ADMIN_UID = "admin_rajon";
const ADMIN_EMAIL = "mdrajonahmed50@gmail.com";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastDate(offsetMs = 5000) {
  return new Date(Date.now() - offsetMs);
}

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated user can read public catalog & store settings, but cannot read PII or write anything", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();

  await assertSucceeds(
    adminDb.collection("categories").doc("cat_pub").set({
      name: "তাজা সবজি",
      iconKey: "eco",
      catalogScope: "public",
      sortOrder: 1,
      createdAt: pastDate(5000),
      updatedAt: pastDate(5000),
    })
  );
  await assertSucceeds(
    adminDb.collection("appSettings").doc("store").set({
      shopOpen: true,
      announcementText: "স্বাগতম",
      updatedAt: pastDate(5000),
    })
  );

  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertSucceeds(unauthDb.collection("categories").where("catalogScope", "==", "public").get());
  await assertSucceeds(unauthDb.collection("products").where("catalogScope", "==", "public").get());
  await assertSucceeds(unauthDb.collection("banners").where("catalogScope", "==", "public").get());
  await assertSucceeds(unauthDb.collection("appSettings").doc("store").get());
  await assertSucceeds(unauthDb.collection("productReviews").where("catalogScope", "==", "public").get());
  await assertSucceeds(unauthDb.collection("appReviews").where("catalogScope", "==", "public").get());

  // Unauthenticated reads on private PII / orders fail, and writes everywhere fail
  await assertFails(unauthDb.collection("orders").where("userId", "==", ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      name: "Alice",
      phone: "01711111111",
      email: "alice@example.com",
      deliveryArea: "বটতলা",
      addressNote: "",
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );
  await assertFails(
    unauthDb.collection("appReviews").doc("rev_unauth").set({
      userId: "guest",
      reviewerName: "Guest",
      rating: 5,
      comment: "Nice",
      catalogScope: "public",
      createdAt: pastDate(),
    })
  );
});

test("Spoofed admin email without email_verified cannot write catalog", async () => {
  const spoofDb = testEnv.authenticatedContext("spoof_uid", {
    email: ADMIN_EMAIL,
    email_verified: false,
  }).firestore();

  await assertFails(
    spoofDb.collection("categories").doc("cat_leafy").set({
      name: "শাক-সবজি",
      iconKey: "eco",
      catalogScope: "public",
      sortOrder: 1,
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );
});

test("Customer profile isolation: owner can create/update; cross-user read/write fails", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, {
    email: "bob@example.com",
    email_verified: true,
  }).firestore();

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      name: "রহিম উদ্দিন",
      phone: "01712345678",
      email: "alice@example.com",
      deliveryArea: "পল্লী বিদ্যুৎ",
      addressNote: "বাড়ি ১২, রোড ৩",
      createdAt: pastDate(10000),
      updatedAt: pastDate(10000),
    })
  );

  // Partial update succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      deliveryArea: "বটতলা",
      updatedAt: pastDate(1000),
    })
  );

  // Cross-user read & unfiltered list fail; Admin can list all registered users
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").get());
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  await assertSucceeds(adminDb.collection("users").get());

  // Ghost field rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: pastDate(500),
    })
  );
});

test("Admin manages categories & products; customers read via filtered catalogScope queries", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();

  // Customer cannot create category
  await assertFails(
    aliceDb.collection("categories").doc("cat_roots").set({
      name: "মূল জাতীয়",
      iconKey: "grass",
      catalogScope: "public",
      sortOrder: 1,
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );

  // Admin creates category + product
  await assertSucceeds(
    adminDb.collection("categories").doc("cat_roots").set({
      name: "আলু ও মূল সবজি",
      iconKey: "grass",
      catalogScope: "public",
      sortOrder: 1,
      createdAt: pastDate(10000),
      updatedAt: pastDate(10000),
    })
  );

  await assertSucceeds(
    adminDb.collection("products").doc("prod_potato").set({
      name: "দেশি লাল আলু",
      categoryId: "cat_roots",
      categoryName: "আলু ও মূল সবজি",
      pricePerBaseUnit: 55,
      unitType: "kg",
      unitLabel: "কেজি",
      minQuantity: 500,
      stepQuantity: 250,
      minQuantityUnit: "gram",
      imageKey: "veg_roots",
      description: "টাটকা বগুড়ার দেশি লাল আলু।",
      benefits: "শক্তি জোগায় এবং হজমে সহায়ক।",
      nutrition: "কার্বোহাইড্রেট, ভিটামিন সি, পটাশিয়াম।",
      inStock: true,
      catalogScope: "public",
      createdAt: pastDate(10000),
      updatedAt: pastDate(10000),
    })
  );

  // Filtered list queries succeed; unfiltered list queries fail
  await assertSucceeds(aliceDb.collection("categories").where("catalogScope", "==", "public").get());
  await assertSucceeds(aliceDb.collection("products").where("catalogScope", "==", "public").get());
  await assertFails(aliceDb.collection("products").get());

  // Product with @DocumentId 'id' field in body rejected
  await assertFails(
    adminDb.collection("products").doc("prod_bad").set({
      id: "prod_bad",
      name: "ভুল পণ্য",
      categoryId: "cat_roots",
      categoryName: "আলু ও মূল সবজি",
      pricePerBaseUnit: 55,
      unitType: "kg",
      unitLabel: "কেজি",
      minQuantity: 500,
      stepQuantity: 250,
      minQuantityUnit: "gram",
      imageKey: "veg_roots",
      description: "বিবরণ",
      benefits: "উপকারিতা",
      nutrition: "পুষ্টি",
      inStock: true,
      catalogScope: "public",
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );

  // Admin deletes category
  await assertSucceeds(adminDb.collection("categories").doc("cat_roots").delete());
});

test("Orders: customer creates PENDING order, queries own orders; admin updates status", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, {
    email: "bob@example.com",
    email_verified: true,
  }).firestore();

  await assertSucceeds(
    aliceDb.collection("orders").doc("ord_1").set({
      userId: ALICE_UID,
      customerName: "রহিম উদ্দিন",
      customerPhone: "01712345678",
      deliveryArea: "কবরস্থান রোড",
      addressNote: "মসজিদ সংলগ্ন",
      paymentMethod: "ক্যাশ অন ডেলিভারি",
      deliveryChargeText: "ফ্রি ডেলিভারি",
      totalAmount: 110,
      itemsSummary: "দেশি লাল আলু (500g) - ৳28",
      items: [{ productId: "prod_potato", name: "দেশি লাল আলু", quantityText: "500g", subtotal: 28 }],
      status: "PENDING",
      createdAt: pastDate(10000),
      updatedAt: pastDate(10000),
    })
  );

  // Alice queries own orders; unfiltered query fails for Alice; Bob cannot read Alice's order
  await assertSucceeds(aliceDb.collection("orders").where("userId", "==", ALICE_UID).get());
  await assertFails(aliceDb.collection("orders").get());
  await assertFails(bobDb.collection("orders").doc("ord_1").get());

  // Customer cannot skip status to DELIVERED
  await assertFails(
    aliceDb.collection("orders").doc("ord_1").update({
      status: "DELIVERED",
      updatedAt: pastDate(1000),
    })
  );

  // Admin can list all orders and update status
  await assertSucceeds(adminDb.collection("orders").get());
  await assertSucceeds(
    adminDb.collection("orders").doc("ord_1").update({
      status: "CONFIRMED",
      updatedAt: pastDate(1000),
    })
  );

  // Future timestamp rejected
  await assertFails(
    adminDb.collection("orders").doc("ord_1").update({
      status: "DELIVERED",
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Order with valid GPS current location succeeds; out-of-range coordinates fail
  await assertSucceeds(
    aliceDb.collection("orders").doc("ord_gps").set({
      userId: ALICE_UID,
      customerName: "রহিম উদ্দিন",
      customerPhone: "01712345678",
      deliveryArea: "বটতলা",
      addressNote: "বটতলা বাজার মোড়",
      latitude: 23.8103,
      longitude: 90.4125,
      locationAddress: "বটতলা রোড, ঢাকা",
      paymentMethod: "ক্যাশ অন ডেলিভারি",
      deliveryChargeText: "ফ্রি ডেলিভারি",
      totalAmount: 180,
      itemsSummary: "টমেটো (1 kg) - ৳80",
      items: [{ productId: "prod_tomato", name: "টমেটো", quantityText: "1 kg", subtotal: 80 }],
      status: "PENDING",
      createdAt: pastDate(5000),
      updatedAt: pastDate(5000),
    })
  );

  await assertFails(
    aliceDb.collection("orders").doc("ord_bad_gps").set({
      userId: ALICE_UID,
      customerName: "রহিম উদ্দিন",
      customerPhone: "01712345678",
      deliveryArea: "বটতলা",
      addressNote: "বটতলা",
      latitude: 120.5,
      longitude: 90.4125,
      paymentMethod: "ক্যাশ অন ডেলিভারি",
      deliveryChargeText: "ফ্রি ডেলিভারি",
      totalAmount: 180,
      itemsSummary: "টমেটো (1 kg) - ৳80",
      items: [{ productId: "prod_tomato", name: "টমেটো", quantityText: "1 kg", subtotal: 80 }],
      status: "PENDING",
      createdAt: pastDate(5000),
      updatedAt: pastDate(5000),
    })
  );
});

test("Messaging threads & subcollection: customer sends message, admin views and replies", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, {
    email: "bob@example.com",
    email_verified: true,
  }).firestore();

  await assertSucceeds(
    aliceDb.collection("threads").doc(ALICE_UID).set({
      userId: ALICE_UID,
      customerName: "রহিম উদ্দিন",
      customerPhone: "01712345678",
      lastMessageText: "আজকে টাটকা লাউ আছে?",
      lastMessageType: "TEXT",
      lastSenderRole: "CUSTOMER",
      unreadByAdmin: 1,
      unreadByCustomer: 0,
      createdAt: pastDate(10000),
      updatedAt: pastDate(10000),
    })
  );

  await assertSucceeds(
    aliceDb.collection("threads").doc(ALICE_UID).collection("messages").doc("msg_1").set({
      threadUserId: ALICE_UID,
      senderId: ALICE_UID,
      senderRole: "CUSTOMER",
      messageType: "TEXT",
      text: "আজকে টাটকা লাউ আছে?",
      createdAt: pastDate(9000),
    })
  );

  // Bob cannot read Alice's thread or messages
  await assertFails(bobDb.collection("threads").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("threads").doc(ALICE_UID).collection("messages").get());

  // Customer cannot spoof ADMIN role
  await assertFails(
    aliceDb.collection("threads").doc(ALICE_UID).collection("messages").doc("msg_spoof").set({
      threadUserId: ALICE_UID,
      senderId: ALICE_UID,
      senderRole: "ADMIN",
      messageType: "TEXT",
      text: "ফ্রি",
      createdAt: pastDate(8000),
    })
  );

  // Admin lists all threads, reads messages, and replies
  await assertSucceeds(adminDb.collection("threads").get());
  await assertSucceeds(adminDb.collection("threads").doc(ALICE_UID).collection("messages").get());
  await assertSucceeds(
    adminDb.collection("threads").doc(ALICE_UID).collection("messages").doc("msg_2").set({
      threadUserId: ALICE_UID,
      senderId: ADMIN_UID,
      senderRole: "ADMIN",
      messageType: "TEXT",
      text: "হ্যাঁ ভাই, একদম টাটকা লাউ আছে!",
      createdAt: pastDate(5000),
    })
  );
});

test("Admin manages offer banners and store settings; customer reads only", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();

  await assertFails(
    aliceDb.collection("banners").doc("ban_1").set({
      title: "Fake Offer",
      subtitle: "Free",
      badgeText: "Offer",
      imageKey: "hero_veggies",
      accentColorKey: "emerald",
      active: true,
      sortOrder: 0,
      catalogScope: "public",
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );

  await assertSucceeds(
    adminDb.collection("banners").doc("ban_1").set({
      title: "টমেটো স্পেশাল অফার",
      subtitle: "আজকে কেজিতে ১০ টাকা ছাড় ও ফ্রি ডেলিভারি",
      badgeText: "আজকের অফার",
      imageKey: "hero_veggies",
      accentColorKey: "mango",
      active: true,
      sortOrder: 0,
      catalogScope: "public",
      createdAt: pastDate(10000),
      updatedAt: pastDate(10000),
    })
  );

  await assertSucceeds(aliceDb.collection("banners").where("catalogScope", "==", "public").get());
  await assertFails(aliceDb.collection("banners").get());

  await assertFails(
    aliceDb.collection("appSettings").doc("store").set({
      shopOpen: false,
      announcementText: "Closed",
      updatedAt: pastDate(),
    })
  );

  await assertSucceeds(
    adminDb.collection("appSettings").doc("store").set({
      shopOpen: true,
      announcementText: "সকাল ৮টা থেকে রাত ১০টা পর্যন্ত ফ্রি ডেলিভারি চলছে!",
      updatedAt: pastDate(5000),
    })
  );

  await assertSucceeds(aliceDb.collection("appSettings").doc("store").get());
});

test("Admin can mark orders/customers seen, edit/delete customers, save offer products, and delete messages; orders allow empty deliveryArea", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      name: "সালমা আক্তার",
      phone: "01712345678",
      email: "alice@example.com",
      deliveryArea: "",
      addressNote: "বাড়ি ৪৫, মেইন রোড",
      createdAt: pastDate(10000),
      updatedAt: pastDate(10000),
    })
  );

  // Admin can mark customer seen and edit customer details
  await assertSucceeds(
    adminDb.collection("users").doc(ALICE_UID).update({
      seenByAdmin: true,
      addressNote: "বাড়ি ৪৫/ক, মেইন রোড",
      updatedAt: pastDate(4000),
    })
  );

  // Customer creates order with empty deliveryArea (only house/road address + GPS)
  await assertSucceeds(
    aliceDb.collection("orders").doc("ord_no_area").set({
      userId: ALICE_UID,
      customerName: "সালমা আক্তার",
      customerPhone: "01712345678",
      deliveryArea: "",
      addressNote: "বাড়ি ৪৫, মেইন রোড",
      paymentMethod: "ক্যাশ অন ডেলিভারি",
      deliveryChargeText: "ফ্রি ডেলিভারি",
      totalAmount: 140,
      itemsSummary: "আলু (2 kg) - ৳140",
      items: [{ productId: "prod_potato", name: "আলু", quantityText: "2 kg", subtotal: 140 }],
      status: "PENDING",
      createdAt: pastDate(4000),
      updatedAt: pastDate(4000),
    })
  );

  // Admin marks order seen and deletes order
  await assertSucceeds(
    adminDb.collection("orders").doc("ord_no_area").update({
      seenByAdmin: true,
      updatedAt: pastDate(2000),
    })
  );
  await assertSucceeds(adminDb.collection("orders").doc("ord_no_area").delete());

  // Admin creates category + product with offer fields
  await assertSucceeds(
    adminDb.collection("categories").doc("cat_offer").set({
      name: "অফার সবজি",
      iconKey: "eco",
      catalogScope: "public",
      sortOrder: 1,
      createdAt: pastDate(4000),
      updatedAt: pastDate(4000),
    })
  );
  await assertSucceeds(
    adminDb.collection("products").doc("prod_offer").set({
      name: "অফার টমেটো",
      categoryId: "cat_offer",
      categoryName: "অফার সবজি",
      pricePerBaseUnit: 80,
      unitType: "kg",
      unitLabel: "কেজি",
      minQuantity: 250,
      stepQuantity: 250,
      minQuantityUnit: "gram",
      imageKey: "veg_roots",
      description: "বিবরণ",
      benefits: "উপকারিতা",
      nutrition: "পুষ্টি",
      inStock: true,
      offerMinQuantity: 1000,
      offerDiscountAmount: 15,
      offerLabel: "১ কেজিতে ১৫৳ ছাড়",
      catalogScope: "public",
      createdAt: pastDate(3000),
      updatedAt: pastDate(3000),
    })
  );

  // Admin can delete a customer message and customer record
  await assertSucceeds(
    aliceDb.collection("threads").doc(ALICE_UID).set({
      userId: ALICE_UID,
      customerName: "সালমা আক্তার",
      customerPhone: "01712345678",
      lastMessageText: "হ্যালো",
      lastMessageType: "TEXT",
      lastSenderRole: "CUSTOMER",
      unreadByAdmin: 1,
      unreadByCustomer: 0,
      createdAt: pastDate(3000),
      updatedAt: pastDate(3000),
    })
  );
  await assertSucceeds(
    aliceDb.collection("threads").doc(ALICE_UID).collection("messages").doc("msg_del").set({
      threadUserId: ALICE_UID,
      senderId: ALICE_UID,
      senderRole: "CUSTOMER",
      messageType: "TEXT",
      text: "হ্যালো",
      createdAt: pastDate(2000),
    })
  );
  await assertSucceeds(
    adminDb.collection("threads").doc(ALICE_UID).collection("messages").doc("msg_del").delete()
  );
  await assertSucceeds(adminDb.collection("users").doc(ALICE_UID).delete());
});

test("Customers can place Prepayment Send Money orders and Admin can save prepaymentNumber and appDownloadUrl", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();

  await assertSucceeds(
    adminDb.collection("appSettings").doc("store").set({
      shopOpen: true,
      announcementText: "ফ্রি ডেলিভারি চলছে!",
      prepaymentNumber: "01784636496",
      enableCod: true,
      enableBkash: true,
      bkashNumber: "01784636496",
      enableNagad: true,
      nagadNumber: "01784636496",
      enableRocket: true,
      rocketNumber: "01784636496",
      appDownloadUrl: "https://github.com/bazar-korun/app/releases/latest/download/app-debug.apk",
      themePreset: "ocean_blue",
      darkThemeMode: "light",
      primaryColorHex: "#0284C7",
      secondaryColorHex: "#F59E0B",
      backgroundColorHex: "#F0F9FF",
      surfaceColorHex: "#FFFFFF",
      headerStartColorHex: "#075985",
      headerEndColorHex: "#0284C7",
      brandTitle: "বাজার করুন",
      brandSubtitle: "টাটকা সবজি • ফ্রি হোম ডেলিভারি",
      freeDeliveryBadgeText: "ফ্রি ডেলিভারি",
      showSearchBar: true,
      searchPlaceholder: "সবজি খুঁজুন...",
      showOfferBanners: true,
      showNoticeBanner: true,
      noticeTitle: "দোকানের নোটিশ",
      allCategoriesChipLabel: "সব সবজি",
      shopClosedMessage: "দোকান বন্ধ আছে",
      homeProductsTitle: "সকল সবজি",
      cartTitle: "আমার কার্ট",
      latestVersionCode: 2,
      latestVersionName: "1.1",
      updateReleaseNotes: "নতুন থিম ও পেমেন্ট আপডেট",
      forceUpdate: false,
      profileThemeMode: "light",
      profileBgColorHex: "#F4F9F5",
      profileCardColorHex: "#FFFFFF",
      profileAccentColorHex: "#15803D",
      profileDefaultName: "সম্মানিত ক্রেতা",
      profileDefaultSubtitle: "বাজার করুন মেম্বার • ফ্রি হোম ডেলিভারি",
      profileMenuTitle: "মেনু ও সেটিংস",
      profileNoticeBtnLabel: "দোকানের ঘোষণা ও ফ্রি ডেলিভারি নোটিশ",
      profileInviteBtnLabel: "বন্ধুদের ইনভাইট করুন (QR ও লিঙ্ক)",
      profileDeliveryCardTitle: "আমার ডেলিভারি তথ্য",
      profileDeliveryCardSubtitle: "সাইন আপ ছাড়াই এখানে আপনার নাম, মোবাইল ও লোকেশন সংরক্ষণ করুন।",
      showProfileNoticeBtn: true,
      showProfileInviteBtn: true,
      showProfileUpdateBtn: true,
      updatedAt: pastDate(5000),
    })
  );

  // Non-admin cannot modify theme or payment settings
  await assertFails(
    aliceDb.collection("appSettings").doc("store").update({
      bkashNumber: "01900000000",
      updatedAt: pastDate(4000),
    })
  );

  await assertSucceeds(
    aliceDb.collection("orders").doc("ord_prepay").set({
      userId: ALICE_UID,
      customerName: "সালমা আক্তার",
      customerPhone: "01712345678",
      deliveryArea: "",
      addressNote: "বাড়ি ৪৫, মেইন রোড",
      paymentMethod: "প্রিপেমেন্ট - বিকাশ (সেন্ড মানি)",
      paymentType: "PREPAYMENT",
      paymentWallet: "বিকাশ",
      paymentNumber: "01784636496",
      paymentSenderPhone: "01712345678",
      paymentTransactionId: "TRX9876543",
      deliveryChargeText: "ফ্রি ডেলিভারি",
      totalAmount: 240,
      itemsSummary: "আলু (2 kg) - ৳110",
      items: [{ productId: "prod_potato", name: "আলু", quantityText: "2 kg", subtotal: 110 }],
      status: "PENDING",
      createdAt: pastDate(2000),
      updatedAt: pastDate(2000),
    })
  );

  // Empty payment method rejected
  await assertFails(
    aliceDb.collection("orders").doc("ord_bad_pay").set({
      userId: ALICE_UID,
      customerName: "সালমা আক্তার",
      customerPhone: "01712345678",
      deliveryArea: "",
      addressNote: "বাড়ি ৪৫",
      paymentMethod: "",
      deliveryChargeText: "ফ্রি ডেলিভারি",
      totalAmount: 240,
      itemsSummary: "আলু (2 kg) - ৳110",
      items: [{ productId: "prod_potato", name: "আলু", quantityText: "2 kg", subtotal: 110 }],
      status: "PENDING",
      createdAt: pastDate(2000),
      updatedAt: pastDate(2000),
    })
  );
});

test("Admin can save SDUI JSON layout and dynamic delivery charge rules; customers place orders with dynamic deliveryFeeAmount", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();

  const validSduiJson = JSON.stringify([
    { id: "sec_notice", type: "NOTICE_BANNER", visible: true },
    {
      id: "promo_eid",
      type: "PROMO_CARD",
      visible: true,
      title: "ঈদ স্পেশাল ছাড়",
      subtitle: "৫০০ টাকার উপরে অর্ডারে ফ্রি ডেলিভারি",
      badgeText: "নতুন অফার",
      ctaText: "দেখুন",
      accentHex: "#15803D",
      actionType: "FILTER_CATEGORY",
      actionTarget: "cat_leafy"
    },
    { id: "sec_products_grid", type: "PRODUCTS_GRID", visible: true }
  ]);

  await assertSucceeds(
    adminDb.collection("appSettings").doc("store").set({
      shopOpen: true,
      announcementText: "৫০০ টাকার উপরে ফ্রি ডেলিভারি!",
      deliveryFeeBdt: 30,
      freeDeliveryMinOrderBdt: 500,
      minOrderAmountBdt: 100,
      sduiLayoutJson: validSduiJson,
      updatedAt: pastDate(5000),
    })
  );

  // Non-admin cannot tamper with SDUI layout or delivery fee
  await assertFails(
    aliceDb.collection("appSettings").doc("store").update({
      deliveryFeeBdt: 0,
      updatedAt: pastDate(4000),
    })
  );

  // Negative delivery fee rejected even for admin
  await assertFails(
    adminDb.collection("appSettings").doc("store").update({
      deliveryFeeBdt: -10,
      updatedAt: pastDate(4000),
    })
  );

  // Customer order with dynamic delivery fee succeeds
  await assertSucceeds(
    aliceDb.collection("orders").doc("ord_dyn_fee").set({
      userId: ALICE_UID,
      customerName: "সালমা আক্তার",
      customerPhone: "01712345678",
      deliveryArea: "",
      addressNote: "বাড়ি ৪৫",
      paymentMethod: "ক্যাশ অন ডেলিভারি",
      deliveryChargeText: "৳30 ডেলিভারি চার্জ",
      deliveryFeeAmount: 30,
      totalAmount: 140,
      itemsSummary: "আলু (2 kg) - ৳110",
      items: [{ productId: "prod_potato", name: "আলু", quantityText: "2 kg", subtotal: 110 }],
      status: "PENDING",
      createdAt: pastDate(2000),
      updatedAt: pastDate(2000),
    })
  );
});

test("Product reviews require DELIVERED order ownership; App reviews & referrals work; Admin can moderate", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, {
    email: "bob@example.com",
    email_verified: true,
  }).firestore();

  // Create category & multi-image product with optional blank description/benefits/nutrition
  await assertSucceeds(
    adminDb.collection("categories").doc("cat_leaf").set({
      name: "শাক-পাতা",
      iconKey: "eco",
      catalogScope: "public",
      sortOrder: 0,
      createdAt: pastDate(10000),
      updatedAt: pastDate(10000),
    })
  );
  await assertSucceeds(
    adminDb.collection("products").doc("prod_spinach").set({
      name: "পালং শাক",
      categoryId: "cat_leaf",
      categoryName: "শাক-পাতা",
      subCategory: "দেশি শাক",
      sortOrder: 1,
      pricePerBaseUnit: 30,
      unitType: "bunch",
      unitLabel: "আঁটি",
      minQuantity: 1,
      stepQuantity: 1,
      minQuantityUnit: "bunch",
      imageKey: "veg_leafy",
      galleryImagesBase64: ["ZmFrZWltZzE=", "ZmFrZWltZzI="],
      description: "",
      benefits: "",
      nutrition: "",
      inStock: true,
      catalogScope: "public",
      createdAt: pastDate(9000),
      updatedAt: pastDate(9000),
    })
  );

  // Alice places order (PENDING)
  await assertSucceeds(
    aliceDb.collection("orders").doc("ord_rev").set({
      userId: ALICE_UID,
      customerName: "রহিম",
      customerPhone: "01712345678",
      deliveryArea: "",
      addressNote: "বাড়ি ১০",
      paymentMethod: "ক্যাশ অন ডেলিভারি",
      deliveryChargeText: "ফ্রি ডেলিভারি",
      totalAmount: 60,
      itemsSummary: "পালং শাক (2 আঁটি) - ৳60",
      items: [{ productId: "prod_spinach", name: "পালং শাক", quantityText: "2 আঁটি", subtotal: 60 }],
      status: "PENDING",
      createdAt: pastDate(8000),
      updatedAt: pastDate(8000),
    })
  );

  // Pending order cannot submit product review yet
  await assertFails(
    aliceDb.collection("productReviews").doc("rev_ord_rev_prod_spinach").set({
      productId: "prod_spinach",
      productName: "পালং শাক",
      orderId: "ord_rev",
      userId: ALICE_UID,
      reviewerName: "রহিম",
      rating: 5,
      comment: "খুবই টাটকা",
      catalogScope: "public",
      createdAt: pastDate(7000),
    })
  );

  // Admin delivers order
  await assertSucceeds(
    adminDb.collection("orders").doc("ord_rev").update({
      status: "DELIVERED",
      updatedAt: pastDate(6000),
    })
  );

  // Bob cannot hijack Alice's delivered order for review
  await assertFails(
    bobDb.collection("productReviews").doc("rev_bob_hijack").set({
      productId: "prod_spinach",
      productName: "পালং শাক",
      orderId: "ord_rev",
      userId: BOB_UID,
      reviewerName: "বব",
      rating: 1,
      comment: "Fake",
      catalogScope: "public",
      createdAt: pastDate(5000),
    })
  );

  // Alice submits product review after delivery
  await assertSucceeds(
    aliceDb.collection("productReviews").doc("rev_ord_rev_prod_spinach").set({
      productId: "prod_spinach",
      productName: "পালং শাক",
      orderId: "ord_rev",
      userId: ALICE_UID,
      reviewerName: "রহিম",
      rating: 5,
      comment: "অসাধারণ টাটকা পালং শাক!",
      catalogScope: "public",
      createdAt: pastDate(5000),
    })
  );

  // Alice submits app review with custom typed name
  await assertSucceeds(
    aliceDb.collection("appReviews").doc("apprev_alice").set({
      userId: ALICE_UID,
      reviewerName: "মোঃ করিম",
      rating: 5,
      comment: "খুব দ্রুত ডেলিভারি পেয়েছি, ধন্যবাদ বাজার করুন!",
      catalogScope: "public",
      createdAt: pastDate(4000),
    })
  );

  // Admin can delete any review; Bob cannot delete Alice's review
  await assertFails(bobDb.collection("appReviews").doc("apprev_alice").delete());
  await assertSucceeds(adminDb.collection("appReviews").doc("apprev_alice").delete());
  await assertSucceeds(adminDb.collection("productReviews").doc("rev_ord_rev_prod_spinach").delete());

  // Referral tracking + full Part B store settings
  await assertSucceeds(
    bobDb.collection("referrals").doc(BOB_UID).set({
      refereeUid: BOB_UID,
      referrerCode: "BKALICE1",
      createdAt: pastDate(3000),
    })
  );
  await assertFails(
    aliceDb.collection("referrals").doc(BOB_UID).set({
      refereeUid: ALICE_UID,
      referrerCode: "BKBOB1",
      createdAt: pastDate(3000),
    })
  );

  await assertSucceeds(
    adminDb.collection("appSettings").doc("store").set({
      shopOpen: true,
      announcementText: "স্বাগতম!",
      sectionCopyJson: JSON.stringify({ homeSearchEmptyTitle: "কোনো পণ্য মেলেনি" }),
      shopOpenLabel: "ডেলিভারি সার্ভিস চালু আছে",
      savedInfoCardTitle: "সংরক্ষিত কাস্টমার তথ্য",
      logoutButtonLabel: "Logout (লগ আউট)",
      tabHomeLabel: "হোম",
      tabCategoriesLabel: "ক্যাটাগরি",
      tabCartLabel: "কার্ট",
      tabMessagesLabel: "মেসেজ",
      tabProfileLabel: "আমি",
      productSortMode: "price_asc",
      showProductRatings: true,
      showAppReviewsSection: true,
      appReviewsSectionTitle: "বাজার করুন অ্যাপ রিভিউ",
      showCategoriesTab: true,
      showCartTab: true,
      showMessagesTab: true,
      showCartDeliveryRuleBanner: true,
      showProfileOrdersSection: true,
      showReferralSection: true,
      qrCustomTitle: "বন্ধুদের ইনভাইট করুন (QR ও লিঙ্ক)",
      qrCustomHint: "QR স্ক্যান করুন",
      socialFacebookUrl: "https://facebook.com/bazarkorun",
      socialWhatsAppNumber: "01784636496",
      socialYouTubeUrl: "",
      socialWebsiteUrl: "",
      showSocialLinks: true,
      launchPopupEnabled: true,
      launchPopupTitle: "শুভ নববর্ষ!",
      launchPopupMessage: "আজ সব সবজিতে ফ্রি ডেলিভারি!",
      launchPopupImageBase64: "ZmFrZXBvcHVw",
      launchPopupCtaText: "অর্ডার করুন",
      updatedAt: pastDate(2000),
    })
  );
});

test("3-level nested categories, expanded selling/display units, manual admin orders & customers, and qrLinks CRUD", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();
  const unauthDb = testEnv.unauthenticatedContext().firestore();

  // 3-level nested category hierarchy
  await assertSucceeds(
    adminDb.collection("categories").doc("cat_l0").set({
      name: "তাজা সবজি",
      iconKey: "eco",
      parentId: "",
      level: 0,
      catalogScope: "public",
      sortOrder: 1,
      createdAt: pastDate(10000),
      updatedAt: pastDate(10000),
    })
  );
  await assertSucceeds(
    adminDb.collection("categories").doc("cat_l1").set({
      name: "শাক-পাতা",
      iconKey: "eco",
      parentId: "cat_l0",
      level: 1,
      catalogScope: "public",
      sortOrder: 2,
      createdAt: pastDate(9000),
      updatedAt: pastDate(9000),
    })
  );
  await assertSucceeds(
    adminDb.collection("categories").doc("cat_l2").set({
      name: "দেশি লাল শাক",
      iconKey: "grass",
      parentId: "cat_l1",
      level: 2,
      catalogScope: "public",
      sortOrder: 3,
      createdAt: pastDate(8000),
      updatedAt: pastDate(8000),
    })
  );

  // Product with half_kg selling unit and custom 250g display price
  await assertSucceeds(
    adminDb.collection("products").doc("prod_nested").set({
      name: "অর্গানিক লাল শাক",
      categoryId: "cat_l0",
      categoryName: "তাজা সবজি",
      subCategoryId: "cat_l1",
      subCategory: "শাক-পাতা",
      subSubCategoryId: "cat_l2",
      subSubCategory: "দেশি লাল শাক",
      sortOrder: 1,
      pricePerBaseUnit: 40,
      unitType: "half_kg",
      unitLabel: "আধা কেজি",
      displayPriceQuantity: 250,
      displayPriceUnit: "gram",
      displayPriceLabel: "২৫০ গ্রাম",
      minQuantity: 250,
      stepQuantity: 250,
      minQuantityUnit: "gram",
      imageKey: "veg_leafy",
      description: "",
      benefits: "",
      nutrition: "",
      inStock: true,
      catalogScope: "public",
      createdAt: pastDate(7000),
      updatedAt: pastDate(7000),
    })
  );

  // Admin creates a manual customer and a manual order & edits it
  await assertSucceeds(
    adminDb.collection("users").doc("manual_cust_1").set({
      userId: "manual_cust_1",
      name: "কামরুল ইসলাম",
      phone: "01799887766",
      email: "",
      deliveryArea: "বটতলা মোড়",
      addressNote: "বাসা ১৪, রোড ২",
      seenByAdmin: true,
      createdAt: pastDate(6000),
      updatedAt: pastDate(6000),
    })
  );
  await assertSucceeds(
    adminDb.collection("orders").doc("ord_manual_1").set({
      userId: "manual_cust_1",
      customerName: "কামরুল ইসলাম",
      customerPhone: "01799887766",
      deliveryArea: "বটতলা মোড়",
      addressNote: "বাসা ১৪, রোড ২",
      paymentMethod: "ক্যাশ অন ডেলিভারি",
      paymentType: "COD",
      deliveryChargeText: "৳20 ডেলিভারি চার্জ",
      deliveryFeeAmount: 20,
      totalAmount: 180,
      itemsSummary: "অর্গানিক লাল শাক (১ কেজি) - ৳160",
      items: [{ productId: "prod_nested", name: "অর্গানিক লাল শাক", quantityText: "১ কেজি", subtotal: 160 }],
      status: "CONFIRMED",
      seenByAdmin: true,
      createdAt: pastDate(5000),
      updatedAt: pastDate(5000),
    })
  );
  await assertSucceeds(
    adminDb.collection("orders").doc("ord_manual_1").update({
      customerName: "মোঃ কামরুল ইসলাম",
      totalAmount: 200,
      itemsSummary: "অর্গানিক লাল শাক + টমেটো",
      status: "DELIVERING",
      updatedAt: pastDate(4000),
    })
  );

  // Admin CRUD for qrLinks; non-admin can read public qrLinks but cannot write
  await assertFails(
    aliceDb.collection("qrLinks").doc("qr_1").set({
      title: "Fake QR",
      description: "Test",
      targetUrl: "https://example.com",
      placement: "all",
      active: true,
      sortOrder: 0,
      catalogScope: "public",
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );
  await assertSucceeds(
    adminDb.collection("qrLinks").doc("qr_1").set({
      title: "অফিসিয়াল পেজ ও পেমেন্ট QR",
      description: "স্ক্যান করে সরাসরি ভিজিট করুন",
      targetUrl: "https://facebook.com/bazarkorun",
      customImageBase64: "ZmFrZXFy",
      placement: "all",
      active: true,
      sortOrder: 0,
      catalogScope: "public",
      createdAt: pastDate(4000),
      updatedAt: pastDate(4000),
    })
  );
  await assertSucceeds(unauthDb.collection("qrLinks").where("catalogScope", "==", "public").get());
  await assertSucceeds(
    adminDb.collection("qrLinks").doc("qr_1").update({
      title: "আপডেটেড QR",
      placement: "profile",
      updatedAt: pastDate(3000),
    })
  );
  await assertSucceeds(adminDb.collection("qrLinks").doc("qr_1").delete());
});






