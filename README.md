# হারাম ব্লকার

একটি শক্তিশালী Android VPN-ভিত্তিক DNS ফিল্টারিং অ্যাপ্লিকেশন যা হারাম কন্টেন্ট এবং অবাঞ্ছিত ওয়েবসাইটগুলি ব্লক করে।

## বৈশিষ্ট্য

### 5টি ব্লকিং বিভাগ
- **প্রাপ্তবয়স্ক**: প্রাপ্তবয়স্ক সামগ্রী (60+ ডোমেইন)
- **জুয়া**: জুয়া এবং বেটিং সাইট (50+ ডোমেইন)
- **ডেটিং**: ডেটিং প্ল্যাটফর্ম (35+ ডোমেইন)
- **অ্যালকোহল/মাদক**: পানীয় এবং মাদক ডেলিভারি (20+ ডোমেইন)
- **সহিংস**: সহিংস কন্টেন্ট (10+ ডোমেইন)

### অতিরিক্ত বৈশিষ্ট্য
- 🔐 **PIN সুরক্ষা**: VPN বন্ধ করার জন্য PIN প্রয়োজন
- 🚀 **স্বয়ংক্রিয় শুরু**: বুট করার সময় স্বয়ংক্রিয়ভাবে সক্রিয় হয়
- 📊 **ব্লক পরিসংখ্যান**: রিয়েল-টাইম ব্লক গণনা এবং সর্বশেষ ব্লক করা ডোমেইন
- ✏️ **কাস্টম তালিকা**: নিজের ব্লক এবং হোয়াইটলিস্ট তৈরি করুন
- 🎨 **Material Design 3**: আধুনিক এবং সুন্দর ইউআই
- 🇧🇩 **বাংলা সমর্থন**: সম্পূর্ণ বাংলা ভাষায়

## প্রযুক্তিগত বিবরণ

- **ভাষা**: Kotlin
- **Min SDK**: 23 (Android 6.0)
- **Target SDK**: 34 (Android 14)
- **Build System**: Gradle (Kotlin DSL)
- **VPN**: Local VPN tunnel সহ DNS interception

## কাজের নীতি

1. ব্যবহারকারী অ্যাপ খুলে VPN টগল সক্রিয় করে
2. VPN সেবা একটি লোকাল VPN টানেল তৈরি করে
3. সমস্ত DNS প্রশ্ন (UDP পোর্ট 53) VPN এর মাধ্যমে রুট হয়
4. অ্যাপ DNS প্যাকেট ইন্টারসেপ্ট করে
5. ডোমেইন নাম ব্লকলিস্টের বিপরীতে চেক করা হয়
6. যদি ব্লক করা হয়: NXDOMAIN প্রতিক্রিয়া পাঠানো হয় (অনুরোধ ব্যর্থ হয়)
7. যদি নিরাপদ হয়: প্রশ্ন 8.8.8.8 এ ফরওয়ার্ড করা হয়
8. ব্লক গণনা বৃদ্ধি এবং ব্রডকাস্ট পাঠানো হয়

## প্রয়োজনীয় অনুমতি

```xml
- android.permission.INTERNET
- android.permission.BIND_VPN_SERVICE
- android.permission.FOREGROUND_SERVICE
- android.permission.FOREGROUND_SERVICE_SPECIAL_USE
- android.permission.RECEIVE_BOOT_COMPLETED
```

## বিল্ড এবং ইনস্টল

### বিল্ড করুন
```bash
./gradlew build
```

### ডিবাগ APK ইনস্টল করুন
```bash
./gradlew installDebug
```

### পরীক্ষা চালান
```bash
./gradlew test
```

## প্রকল্প কাঠামো

```
Haram-Blocker/
├── settings.gradle.kts
├── build.gradle.kts
├── gradle.properties
├── gradle/
│   ├── wrapper/
│   │   └── gradle-wrapper.properties
│   └── libs.versions.toml
├── app/
│   ├── build.gradle.kts
│   ├── proguard-rules.pro
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/pakumia/haramblocker/
│       │   ├── HaramBlockerApp.kt
│       │   ├── data/
│       │   │   ├── PrefsManager.kt
│       │   │   └── HaramBlocklist.kt
│       │   ├── service/
│       │   │   ├── BlockerVpnService.kt
│       │   │   └── BootReceiver.kt
│       │   ├── ui/
│       │   │   ├── MainActivity.kt
│       │   │   ├── SettingsActivity.kt
│       │   │   ├── BlocklistActivity.kt
│       │   │   └── DomainListAdapter.kt
│       │   └── util/
│       │       ├── DnsPacket.kt
│       │       └── IpPacketUtil.kt
│       └── res/
│           ├── layout/
│           │   ├── activity_main.xml
│           │   ├── activity_settings.xml
│           │   ├── activity_blocklist.xml
│           │   └── item_domain.xml
│           ├── drawable/
│           │   ├── ic_launcher.xml
│           │   ├── ic_shield.xml
│           │   ├── ic_add.xml
│           │   └── ic_delete.xml
│           ├── values/
│           │   ├── strings.xml
│           │   ├── colors.xml
│           │   └── themes.xml
│           └── xml/
│               ├── data_extraction_rules.xml
│               └── backup_scheme.xml
├── README.md
└── .gitignore
```

## নির্ভরতা

- `androidx.core:core-ktx:1.12.0`
- `androidx.appcompat:appcompat:1.6.1`
- `com.google.android.material:material:1.11.0`
- `androidx.constraintlayout:constraintlayout:2.1.4`
- `androidx.lifecycle:lifecycle-service:2.7.0`
- `androidx.preference:preference-ktx:1.2.1`
- `org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3`

## লেখক

**PakuMia** - প্রাথমিক উন্নয়ন

## লাইসেন্স

এই প্রকল্পটি MIT লাইসেন্সের অধীন।

## ডিসক্লেইমার

এই অ্যাপ্লিকেশনটি শিক্ষামূলক এবং পারিবারিক সুরক্ষার উদ্দেশ্যে ডিজাইন করা হয়েছে। এটি দায়িত্বশীলভাবে ব্যবহার করুন।

---

**তৈরি**: 2026-06-16  
**স্ট্যাটাস**: উন্নয়ন সম্পূর্ণ
