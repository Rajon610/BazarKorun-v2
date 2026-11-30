# বাজার করুন — GitHub দিয়ে APK আর Firebase দিয়ে চালানো

এই ফোল্ডারটা আপনার ৩০ নভেম্বরের ফাইলের GitHub-রেডি ভার্সন। কোডে বড় কোনো বদল করা হয়নি, শুধু GitHub আর Firebase-এ নিতে যা লাগে সেটা ঠিক করে দেওয়া হয়েছে।

## যা যাচাই করা হয়েছে (৩০ নভেম্বর ২০২৬)

- Firebase ইতিমধ্যে জোড়া আছে: `app/google-services.json` আছে, প্রজেক্ট `gen-lang-client-0152082466`, প্যাকেজ `com.aistudio.bazarkorun.kxzpmq`
- Firestore ডাটাবেস: `ai-studio-android-bazarkor-85707cca-cfce-4608-87b0-bbfce179995c` — এটা আলাদা প্রজেক্ট না, ওই প্রজেক্টের ভেতরের ডাটাবেস
- অ্যাডমিন: `mdrajonahmed50@gmail.com` ও `tuberrajon610@gmail.com`
- GitHub Actions workflow আছে: `.github/workflows/build-android-apk.yml` — JDK 21 দিয়ে `./gradlew assembleDebug` চালায়, `app-debug` নামে APK আপলোড করে
- `google-services.json` ফাইলটার JSON ঠিক আছে, workflow ফাইলটার YAML ঠিক আছে
- `.gitignore` ঠিক আছে — `google-services.json` GitHub-এ যাবে, `debug.keystore`, `local.properties`, `.env` যাবে না (workflow নিজে debug keystore বানিয়ে নেয়)

## যা যোগ করা হয়েছে

- `.firebaserc` — ডিফল্ট Firebase প্রজেক্ট `gen-lang-client-0152082466` লেখা আছে, তাই Firebase CLI-তে আর প্রজেক্ট খুঁজতে হবে না
- `gradlew` ফাইলটাকে চালানোর অনুমতি দেওয়া হয়েছে
- এই নির্দেশনা ফাইলটা

## GitHub দিয়ে APK বানানো (ফ্রি)

সতর্কতা: শুধু zip ফাইলটা GitHub-এ আপলোড করলে বিল্ড হবে না। zip খুলে তার ভেতরের ফাইলগুলো আপলোড করতে হবে।

১. github.com-এ ফ্রি অ্যাকাউন্ট খুলে public repo বানান, নাম যেমন `bazar-korun`
২. এই zip খুলে সব ফাইল repo-তে আপলোড করুন (GitHub ওয়েবে "uploading an existing file" দিয়ে, অথবা git দিয়ে push করে)
৩. Actions ট্যাবে `Build Android APK` রান হতে দিন। সবুজ হলে `app-debug` artifact ডাউনলোড করুন — এটাই APK
৪. ফোনে ইনস্টল করে পরীক্ষা করুন
৫. Releases → Draft a new release → ট্যাগ `v1.0` → `app-debug.apk` attach করে Publish করুন

## আপডেটের লিংক ঠিক করা (জরুরি)

অ্যাপের ভেতরে ডাউনলোড লিংক এখনো পুরনো placeholder:

`https://github.com/bazar-korun/app/releases/latest/download/app-debug.apk`

আপনার repo বানানোর পর আসল লিংক হবে:

`https://github.com/<আপনার-username>/<আপনার-repo-নাম>/releases/latest/download/app-debug.apk`

এটা বদলাতে হবে, নাহলে কাস্টমারের অ্যাপে আপডেটের লিংক ভুল জায়গায় যাবে। দুইভাবে করা যায়:

- অ্যাপের Admin Controls থেকে StoreSettings-এর `appDownloadUrl` বদলে দিন, অথবা
- কোডে `app/src/main/java/com/example/data/DefaultCatalog.kt`-এর ১০ নম্বর লাইন বদলে দিন

পরের ভার্সনে `app/build.gradle.kts`-এ versionCode ১ থেকে ২ করবেন, আর Firestore-এ `latestVersionCode` ২ ও `forceUpdate` true করলে কাস্টমারের অ্যাপে জোর করে আপডেটের পপ-আপ আসবে।

## Firebase নিয়ে একটা কথা

- অ্যান্ড্রয়েড অ্যাপের Firebase (Firestore + Google Auth) আগেই জোড়া আছে, এটা আলাদা করে আর ইমপোর্ট করতে হবে না
- ওয়েব অ্যাপের Firebase Hosting-এর জন্য আলাদা ওয়েব কনফিগ লাগে, সেটা এখনো বাকি আছে — এটা এই APK-র কাজ আটকাবে না
- Public repo-তে `google-services.json` দেখা যাবে, এটা অ্যান্ড্রয়েড অ্যাপের জন্য স্বাভাবিক। এতে কোনো পাসওয়ার্ড নেই। `.env` বা keystore ফাইল GitHub-এ দেবেন না

## Muse দিয়ে সরাসরি GitHub-এ পাঠাতে চাইলে

GitHub এখনো Muse-এর সঙ্গে কানেক্ট করা নেই। আপনি চাইলে GitHub কানেক্ট করলে Muse নিজে repo বানিয়ে কোড পাঠিয়ে দিতে পারবে, আর Actions-এ বিল্ড হলো কিনা সেটাও দেখে দিতে পারবে। কানেক্ট করতে বললেই লিংক দেবো।
