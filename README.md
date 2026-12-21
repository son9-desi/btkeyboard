# แป้นพิมพ์บลูทูธ (Android 9 ขึ้นไป)

## บิลด์
1. flutter create --platforms=android --org com.example btkeyboard
2. ก๊อปโฟลเดอร์ lib และ android จากไฟล์ zip ไปทับในโปรเจกต์
3. เปิด android/app/build.gradle.kts แก้ minSdk = flutter.minSdkVersion เป็น minSdk = 28
4. เปิด android/app/src/main/AndroidManifest.xml เพิ่มเหนือบรรทัด <application

    <uses-permission android:name="android.permission.BLUETOOTH" android:maxSdkVersion="30"/>
    <uses-permission android:name="android.permission.BLUETOOTH_CONNECT"/>
    <uses-permission android:name="android.permission.BLUETOOTH_ADVERTISE"/>

5. flutter build apk --release

## ใช้งาน
1. เปิดบลูทูธ กด "เริ่ม" และอนุญาตสิทธิ์ แล้วกด "เริ่ม" อีกครั้ง
2. ถ้าเคยจับคู่มือถือกับคอมไว้ ให้ลบการจับคู่ทั้งสองฝั่งก่อน
3. ที่คอม: Add Bluetooth device แล้วเลือกมือถือ
4. ถ้ายังไม่ขึ้นว่าเชื่อมต่อ กด "เชื่อมต่อ" แล้วเลือกคอม
5. พิมพ์ไทย: กด "ไทย/EN" (คอมต้องเพิ่มภาษาไทยไว้)
# btkeyboard
