# Dataset · Skygarden: Cloudroot Run

โปรเจกต์นี้เป็นเกม 2D platformer เขียนด้วย Java ไม่มีส่วน AI หรือ machine learning จึงไม่มี dataset และไม่มีไฟล์โมเดลที่เทรน

ข้อมูลที่เกมใช้มีดังนี้ และอยู่ในโฟลเดอร์โค้ดที่ส่งแล้ว

- **ภาพในเกม** (sprite, tile, หน้าจอ UI) 54 ไฟล์ PNG อยู่ใน `Skygarden-Project/resources/assets/`
- **แผนที่ด่าน** 4 ภูมิประเทศ ยาว 576 ช่อง เขียนเป็นโค้ดใน `Skygarden-Project/src/skygarden/CourseLayout.java` ไม่ได้อ่านจากไฟล์ข้อมูลภายนอก
- **เสียงเพลงและเอฟเฟกต์** สังเคราะห์ขึ้นตอนรันใน `SoundEngine.java` ไม่มีไฟล์เสียง
