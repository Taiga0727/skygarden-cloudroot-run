# Skygarden: Cloudroot Run

ซอร์สโค้ด: https://github.com/Taiga0727/skygarden-cloudroot-run

เกมแพลตฟอร์ม 2D สไตล์ Botanical Art Nouveau Pixel Art เขียนด้วย **Java 17 & Swing** (พร้อมระบบเสียงเพลง BGM + SFX สังเคราะห์ในตัว ไม่ต้องลงไลบรารีเพิ่ม) ผู้เล่นรับบทหุ่นยนต์ช่างสวนตัวน้อย ออกผจญภัยข้าม 4 ภูมิประเทศ ปราบ 3 บอสใหญ่ และพิชิต **มังกรพ่นไฟ Emberroot Dragon** เพื่อช่วย **เจ้าหญิงฟลอร่า (Princess Flora)**

![Gameplay Meadow](docs/images/screenshots/gameplay-meadow.png)

| Volcanic Lava Biome | Anime Boss Cut-In | Princess Flora Rescued |
| :---: | :---: | :---: |
| ![Volcanic Lava](docs/images/screenshots/biome-volcanic-lava.png) | ![Boss Cut-In](docs/images/screenshots/boss-dragon-cutin.png) | ![Victory](docs/images/screenshots/victory-princess.png) |

---

## ดาวน์โหลดและเปิดเล่นทันที (Java 17+)

### วิธีที่ 1: เล่นจากไฟล์ `skygarden.jar` ที่อยู่ในโฟลเดอร์นี้
1. เปิด Terminal / PowerShell ในโฟลเดอร์โปรเจกต์
2. รัน:
```powershell
java -jar skygarden.jar
```

### วิธีที่ 2: คอมไพล์และรันทดสอบจากซอร์สโค้ด
```powershell
powershell -ExecutionPolicy Bypass -File .\build.ps1 -Verify
java -jar .\dist\skygarden.jar
```

---

## จุดเด่นของเกม

- **คัตซีนเปิดเรื่องแบบแอนิเมชัน (~10 วินาที):** ท่านผู้เฒ่าเรือนกระจกขอความช่วยเหลือให้ไปปราบมังกรพ่นไฟและช่วยเจ้าหญิงฟลอร่า (กด `Space` เลื่อนฉาก หรือ `Esc` ข้ามได้)
- **4 ภูมิประเทศต่อเนื่อง (576 ช่อง + 5 ธงเช็กพอยต์):**
  1. **Act 1 — Sunlit Meadow:** ลำแสงแดดเฉียง ละอองเกสรทอง ฝึกกระโดด สปริงหน้าผา 5 ช่อง และนกบินโฉบ
  2. **Act 2 — Overgrown Canopy:** พื้นหินมอสหยก เถาวัลย์ห้อยระย้า หิ่งห้อยเรืองแสง ห้องกลับแรงโน้มถ่วงพร้อมหนามเพดาน และ **Boss 1: Goliath Stag King (2 HP)**
  3. **Act 3 — Scorched Sunset Terrace:** ซากโบราณสีอำพัน กลีบดอกไม้ปลิว เซ็นติเนลยิงลำแสงพลาสมา และ **Boss 2: Solar Valkyrie (3 HP)**
  4. **Act 4 — Volcanic Dragon Lair:** หินออบซิเดียนรอยแยกแมกมา สะพานแตกร้าวเหนือ **บ่อลาวาเดือดปะทุ** และ **Final Boss: Emberroot Fire Dragon (3 HP)** หน้ากรงคริสตัลของเจ้าหญิงฟลอร่า
- **คัตซีนเปิดตัวบอสสไตล์อนิเมะญี่ปุ่น (Anime Cut-In):** แถบสปีดไลน์ทแยง + ภาพบอสซูมใหญ่ + ฉายา + คำท้าทาย + หลอดเลือดบอส (Boss HP Bar)
- **มอนสเตอร์ดุดันตอบสนองผู้เล่น:** แยกเขี้ยว/ขึ้นสัญลักษณ์ `!` เตือนก่อนพุ่งชาร์จ (`WalkerEnemy`), กระโจนงับ (`HopperEnemy`), นกบินโฉบ (`SwoopBirdEnemy`), เซ็นติเนลยิงลำแสง (`BeamSentinelEnemy`), และต้นไม้พ่นสปอร์ (`PuffPlant`)
- **Game Feel & VFX จัดเต็ม:** Coyote Time, Jump Buffering, Variable Jump Height (แตะสั้นโดดเตี้ย/กดค้างโดดสูง), ควันกระโดด/ลงพื้น "ตุ๊บ", วงแหวนโดดกลางอากาศ, Hit-stop, Screen Shake, และ Stomp Combo
- **ระบบเสียงเพลง 16-bit BGM & 21 SFX (`SoundEngine.java`):** สังเคราะห์สดด้วย `javax.sound.sampled` ไม่ต้องพึ่งไฟล์เสียงภายนอก กด `M` เพื่อเปิด/ปิดเสียงได้ทุกเมื่อ

---

## ปุ่มควบคุม

| ปุ่ม | การควบคุม |
| --- | --- |
| `A` / `D` หรือ `←` / `→` | เดินซ้าย / ขวา |
| `Space` (แตะสั้น / กดค้าง) | กระโดดเตี้ย / สูง หรือกระโดดกลางอากาศเมื่อมีขนนก |
| `Enter` | เลือกเมนู / เล่นต่อจากธงเช็กพอยต์ล่าสุดหลังแพ้ |
| `M` | เปิด / ปิดเสียงเพลงและเอฟเฟกต์ |
| `Esc` | พักเกม / ข้ามคัตซีน |
| `F1` | เปิดหน้าวิธีเล่น |
| `R` | เริ่มด่านใหม่ทันที |

---

## โครงสร้างสาธิต OOP 4 เสาหลัก (สำหรับส่งอาจารย์)

| หลัก OOP | ตำแหน่งในโค้ด | รายละเอียด |
| --- | --- | --- |
| **Encapsulation** | [Player.java](src/skygarden/Player.java), [CourseLayout.java](src/skygarden/CourseLayout.java) | ซ่อนสถานะ `health`, `immunityTicks`, `shield`, `featherTicks` เป็น `private` และควบคุมผ่านเมธอดปลอดภัย ส่วนแผนที่ด่านเก็บเป็น `private` และให้คลาสอื่นอ่านได้อย่างเดียว (`tile()`, `enemies()` คืนลิสต์ที่แก้ไม่ได้) |
| **Inheritance (Multi-Level)** | [Actor.java](src/skygarden/Actor.java) → [Enemy.java](src/skygarden/Enemy.java) → [BossEnemy.java](src/skygarden/BossEnemy.java) | สืบทอดพิกัด ความเร็ว แรงโน้มถ่วง และระบบเลือดหลายหลอด/โหมดโกรธของบอสอย่างเป็นลำดับชั้น |
| **Polymorphism** | [Level.java](src/skygarden/Level.java), [SceneRenderer.java](src/skygarden/SceneRenderer.java) กับ `List<Enemy>` (8 คลาสลูก) | เรียก `reactToPlayer()`, `updateBehavior()`, `usesGravity()`, `spriteFrame()`, `sprite()`, `kicksUpDust()` บนลูกกระจ๊อก 5 ชนิดและบอส 3 ตัว ตัวเกม (`Level`, `CollisionSystem`) และการวาดศัตรูไม่มีการเช็กชนิดด้วย `instanceof` (ที่เหลืออยู่มีแค่ฉากเปิดตัวบอสใน `GameUi` ซึ่งเลือกสีและภาพประจำบอสแต่ละตัว เป็นงานของฝั่งหน้าจอ) |
| **Abstraction** | [Stompable.java](src/skygarden/Stompable.java) & [CollisionSystem.java](src/skygarden/CollisionSystem.java) | interface `Stompable` มี `canBeStomped()`, `onStomp()`, `bounceStomper()` และขั้นตอนเหยียบใน `CollisionSystem` เรียกผ่าน interface นี้อย่างเดียว (มอนทั่วไปตายใน 1 ครั้ง ส่วนบอสลดเลือด เข้าโหมดโกรธ และเด้งตัวเอกแรงกว่า) |

**การแบ่งหน้าที่ของคลาส (MVC):** ข้อมูลและกติกาเกม (`Level`, ศัตรู, `CourseLayout`, การคิด rank ใน `Level.rank()`) ไม่รู้จักหน้าจอเลย ส่วนการวาดอยู่ใน `SceneRenderer` และ `GameUi` และ `GamePanel` ทำแค่รับปุ่ม วน game loop และสลับหน้าจอ

**แผนภาพคลาส (Class Diagram) ครบทั้ง 35 คลาส:** [docs/images/class-diagram.svg](docs/images/class-diagram.svg) (ไฟล์รูป PNG ความละเอียดสูง: [class-diagram.png](docs/images/class-diagram.png)) และคำอธิบายแบบข้อความใน [docs/UML.md](docs/UML.md)

![Class Diagram](docs/images/class-diagram.png)

---

## โครงสร้างโฟลเดอร์

```text
Skygarden-Project/
├── README.md              คู่มือนี้
├── build.ps1              สคริปต์คอมไพล์ + รันเทสต์ (-Verify) + สร้าง dist/skygarden.jar
├── skygarden.jar          ตัวเกมพร้อมเล่น (java -jar skygarden.jar)
├── src/skygarden/         ซอร์สโค้ด Java ทั้งหมด (35 ไฟล์)
├── test/skygarden/        GameAcceptance.java เทสต์อัตโนมัติ + บอทเล่นจบ 3 บอส
├── resources/assets/      ภาพ sprite / tile / UI ที่เกมโหลดตอนรัน
├── docs/
│   ├── UML.md             แผนภาพคลาสแบบข้อความ (mermaid) + วิธีอ่านสัญลักษณ์
│   ├── UI-DESIGN.md       แนวคิดการออกแบบหน้าจอ
│   └── images/
│       ├── class-diagram.svg / .png   แผนภาพคลาสครบ 35 คลาส
│       └── screenshots/               ภาพหน้าจอเกม
├── dataset/               เกมนี้ไม่มี dataset (README.md อธิบายว่าข้อมูลที่เกมใช้อยู่ตรงไหน)
├── references/            รายการเอกสารอ้างอิง (README.md) + ไฟล์ PDF ของเอกสารที่ดาวน์โหลดได้
└── tools/                 สคริปต์ Python (Pillow) ที่ใช้ตัดและจัดภาพ sprite ตอนเตรียมไฟล์ใน resources/
                           (ต้องมีภาพต้นฉบับในโฟลเดอร์ art/originals ซึ่งไม่ได้รวมมาด้วย ไม่จำเป็นต่อการเล่นหรือคอมไพล์)
```
