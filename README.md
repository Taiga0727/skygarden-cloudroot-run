# Skygarden: Cloudroot Run

เกมแพลตฟอร์ม 2D เขียนด้วย Java 17 และ Swing โปรเจกต์จบของวิชา **CSS232 Object-Oriented Programming** มจธ. (KMUTT)

ผู้เล่นเป็นหุ่นยนต์ช่างสวน ต้องเดินทางข้าม 4 ภูมิประเทศ ปราบบอส 3 ตัว แล้วช่วยเจ้าหญิงฟลอร่าจากมังกรพ่นไฟ ทั้งเกมเป็น Java ล้วน ไม่ใช้ไลบรารีภายนอก เพลงและเสียงเอฟเฟกต์สังเคราะห์ขึ้นตอนรันด้วย `javax.sound.sampled`

![Gameplay](Skygarden-Project/docs/images/screenshots/gameplay-meadow.png)

| ด่านภูเขาไฟ | ฉากเปิดตัวบอส | ช่วยเจ้าหญิงสำเร็จ |
| :---: | :---: | :---: |
| ![Volcanic](Skygarden-Project/docs/images/screenshots/biome-volcanic-lava.png) | ![Boss cut-in](Skygarden-Project/docs/images/screenshots/boss-dragon-cutin.png) | ![Victory](Skygarden-Project/docs/images/screenshots/victory-princess.png) |

## เล่นเลย

ต้องมี **Java 17 ขึ้นไป** (เช็กด้วย `java -version`)

```powershell
git clone https://github.com/Taiga0727/skygarden-cloudroot-run.git
cd skygarden-cloudroot-run/Skygarden-Project
java -jar skygarden.jar
```

คอมไพล์เองจากซอร์สโค้ดและรันเทสต์ทั้งหมด (Windows PowerShell):

```powershell
cd Skygarden-Project
powershell -ExecutionPolicy Bypass -File .\build.ps1 -Verify
java -jar .\dist\skygarden.jar
```

`build.ps1 -Verify` คอมไพล์ด้วย `-Xlint:all -Werror` แล้วรัน `GameAcceptance` ซึ่งมีเทสต์ 9 กลุ่ม รวมถึงบอทที่เล่นจนจบทั้ง 3 บอส ทดสอบแล้วผ่านทั้ง JDK 21 และ JDK 27

| ปุ่ม | การควบคุม |
| --- | --- |
| `A` / `D` หรือ `←` / `→` | เดินซ้าย / ขวา |
| `Space` | กระโดด (แตะสั้นกระโดดเตี้ย กดค้างกระโดดสูง) |
| `Enter` | เลือกเมนู / เล่นต่อจากธงล่าสุดหลังแพ้ |
| `Esc` | พักเกม / ข้ามคัตซีน |
| `M` | เปิด / ปิดเสียง |
| `F1` | วิธีเล่น |
| `R` | เริ่มด่านใหม่ |

## ในเกมมีอะไร

- 4 ภูมิประเทศต่อกันยาว 576 ช่อง มีธงเช็กพอยต์ 5 จุด
- บอส 3 ตัว: Goliath Stag King (2 HP), Solar Valkyrie (3 HP), Emberroot Dragon (3 HP) แต่ละตัวมีฉากเปิดตัวและหลอดเลือด
- ศัตรู 5 แบบที่ตอบสนองต่อผู้เล่น เช่น ด้วงที่ขู่ก่อนพุ่งชน นกที่บินโฉบ ป้อมที่เล็งแล้วยิงลำแสง
- การควบคุมแบบ coyote time, jump buffering และกระโดดสูงต่ำตามการกดปุ่ม
- จัดอันดับ S / A / B ตามจำนวนครั้งที่ต้องเล่นต่อจากธง

## การออกแบบเชิงวัตถุ

| หลัก | ในโค้ด |
| --- | --- |
| Encapsulation | ฟิลด์เป็น `private` ทั้งหมด สถานะของ `Player` เปลี่ยนได้ผ่านเมธอดอย่าง `takeDamage()` เท่านั้น และ `CourseLayout` ให้คลาสอื่นอ่านแผนที่ได้อย่างเดียว |
| Inheritance | `Actor` → `Enemy` → `BossEnemy` → บอส 3 ตัว (สืบทอดหลายระดับ) |
| Polymorphism | ศัตรูทั้ง 8 ชนิดอยู่ใน `List<Enemy>` เดียว `Level` เรียก `updateBehavior()` และ `SceneRenderer` เรียก `sprite()` กับทุกตัวโดยไม่เช็กชนิดด้วย `instanceof` |
| Abstraction | interface `Stompable` (`canBeStomped`, `onStomp`, `bounceStomper`) ระบบชนเรียกผ่าน interface นี้อย่างเดียว |

นอกจากนี้ยังแบ่งหน้าที่แบบ Model / View / Controller (`Level` / `SceneRenderer`, `GameUi` / `GamePanel`) และใช้ Template Method pattern ใน `BossEnemy`

![Class diagram](Skygarden-Project/docs/images/class-diagram.png)

แผนภาพคลาสครบทั้ง 35 คลาส: [SVG](Skygarden-Project/docs/images/class-diagram.svg) · [PNG](Skygarden-Project/docs/images/class-diagram.png) · [คำอธิบายแบบข้อความ](Skygarden-Project/docs/UML.md)

## โครงสร้าง repo

```text
skygarden-cloudroot-run/
├── README.md                 หน้านี้
├── report/                   รายงานโครงงาน (PDF)
├── slides/                   สไลด์นำเสนอ (PPTX ผ่าน Git LFS และ PDF)
└── Skygarden-Project/        ตัวโปรเจกต์ที่ส่งอาจารย์
    ├── README.md             คู่มือฉบับเต็ม: วิธีเล่น ระบบในเกม และโครงสร้าง OOP
    ├── src/skygarden/        ซอร์สโค้ด Java (35 ไฟล์)
    ├── test/skygarden/       เทสต์อัตโนมัติ GameAcceptance.java
    ├── resources/assets/     ภาพที่เกมใช้
    ├── docs/                 UML, การออกแบบ UI, ภาพประกอบ
    ├── dataset/              เกมนี้ไม่มี dataset (มีไฟล์อธิบาย)
    ├── references/           รายการเอกสารอ้างอิง
    ├── tools/                สคริปต์ Python ที่ใช้เตรียมภาพ sprite
    ├── build.ps1
    └── skygarden.jar
```

รายละเอียดทั้งหมดอยู่ใน [Skygarden-Project/README.md](Skygarden-Project/README.md) ส่วนเอกสารอ้างอิงดูได้ที่ [references/README.md](Skygarden-Project/references/README.md) (ไฟล์ PDF ของเอกสารอ้างอิงไม่ได้อัปขึ้น repo นี้ เพราะเป็นเอกสารมีลิขสิทธิ์ ในรายการมีลิงก์ไปยังต้นฉบับ)
