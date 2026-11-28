# SMS Forwarder (Family) — Setup Guide

Yeh app mummy ke phone (Android) mein install hogi aur unki **puri jaankari aur agreement ke saath** har incoming SMS ko aapke Telegram par bhej degi.

---

## Step 1: Apna Telegram Bot banayein (sirf ek baar)

1. Telegram mein `@BotFather` ko search karke open karein.
2. `/newbot` bhejein.
3. Bot ka naam aur username set karein (username ke end mein `bot` hona chahiye, jaise `mummy_sms_forwarder_bot`).
4. BotFather aapko ek **Bot Token** dega, jaisa: `123456789:AAExampleTokenHere`. Isse safe rakhein.

## Step 2: Apna Chat ID nikalein

1. Apne naye bot ko Telegram mein search karke usse koi bhi message bhejein (jaise "hi"), taaki bot ko pata chale aap kaun hain.
2. Browser mein yeh URL kholein (token apna daalein):
   `https://api.telegram.org/bot<TOKEN>/getUpdates`
3. Response mein `"chat":{"id":123456789,...}` jaisa kuch dikhega. Yeh number aapka **Chat ID** hai.

## Step 3 (Easy, sirf phone/browser se): GitHub se free APK build karein

1. github.com par free account → **New repository** (private).
2. Zip ki saari files upload karein (hidden `.github` folder bhi zaroor).
3. **Actions** tab → *Build APK* complete hone dein (3-5 min).
4. Run kholein → **Artifacts** se `SmsToTelegram-apk` download karein → zip ke andar `app-debug.apk`.

## Step 3 (Alternative): Android Studio se build

1. [Android Studio](https://developer.android.com/studio) install karein (free hai).
2. Is poore `SmsToTelegram` folder ko Android Studio mein **Open** karein.
3. Gradle sync hone dein (pehli baar thoda time lagega, internet chahiye).
4. Build menu > **Build Bundle(s) / APK(s) > Build APK(s)**.
5. APK file `app/build/outputs/apk/debug/app-debug.apk` mein milegi.

## Step 4: Mummy ke phone mein install karein

1. APK file unke phone mein transfer karein (WhatsApp/USB/Drive se).
2. Install karte waqt "Unknown sources" allow karna pad sakta hai (Settings mein prompt aayega).
3. App kholein — ek **consent screen** dikhegi jisme saaf likha hai ki SMS forward honge. Mummy khud "Main sehmat hoon, Allow karo" dabayengi.
4. Uske baad Android ka permission popup aayega — "Allow" karna hoga.
5. Aap khud (ya mummy) Bot Token aur Chat ID daal kar "Save karein" dabayein.
6. Bas — ab jo bhi SMS aayega, turant Telegram par aa jayega.

---

## Step 5: Background mein chalane ke liye (zaroori)

1. "Save karein" dabane par ek **notification** dikhegi ("SMS Forwarder chalu hai") — yeh hamesha dikhni chahiye, ise band mat karein. Yeh app ko background mein zinda rakhti hai aur Mummy ko dikhati hai ki app active hai.
2. App mein **"Background mein chalne dein (battery)"** button dabayein aur "Allow" karein.
3. Xiaomi/Oppo/Vivo/Realme/Samsung par ek aur step: Settings > Apps > SMS Forwarder > **Autostart ON** aur Battery > **No restrictions**.
4. App ko Recent Apps se swipe karke "Force stop" mat karein — force stop karne par Android SMS bhejna band kar deta hai jab tak app dobara na khule.
5. Phone restart hone par app khud dobara chalu ho jaati hai.
6. Agar internet band ho ya app kill ho jaye, SMS pehle phone mein save hota hai aur internet aate hi Telegram par bhej diya jaata hai (kuch nahi khota). Har ~15 min mein app khud check karti hai ki service chal rahi hai.

## Important Notes

- **Transparency zaroori hai**: App ki consent screen edit mat karein taaki woh vague ho jaye — mummy ko hamesha pata hona chahiye ki yeh app chal rahi hai.
- Mummy kabhi bhi **Settings > Apps > SMS Forwarder (Family) > Permissions** mein jaake SMS access band kar sakti hain, ya app uninstall kar sakti hain.
- Bot Token kisi aur ke saath share na karein — jiske paas token hai, woh bhi messages bhej/receive kar sakta hai.
- Kuch phones (Xiaomi/Oppo/Vivo) mein "battery optimization" ki wajah se background apps band ho jaate hain. Agar SMS forward hone band ho jayein, toh phone ki Settings mein is app ko "no battery restriction" / "autostart allowed" karna padega.
- Android 13+ par sideloaded app ke liye SMS permission blocked ho sakti hai: Settings > Apps > SMS Forwarder > ⋮ > "Allow restricted settings" karein, phir permission dein.
- Minimum Android version ab 8.0 (API 26) hai.
- Yeh app sirf Android ke liye hai — iPhone/iOS par third-party apps SMS read nahi kar sakte (Apple ka restriction hai).
