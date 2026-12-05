# คู่มือสำหรับเพื่อน: ทดสอบเกม & โยนให้ AI ทำรูปเล่มส่งอาจารย์ (Skygarden)

ไฟล์นี้สรุปครบทุกอย่างสำหรับ **(1) เปิดเล่นและทดสอบเกม Skygarden** และ **(2) ก๊อปปี้ข้อมูล + Prompt ไปโยนให้ AI (ChatGPT / Gemini / Claude) ช่วยเขียนรูปเล่มรายงานโครงงาน OOP ฉบับสมบูรณ์** โดยข้อมูลทุกบรรทัดตรงกับซอร์สโค้ดจริง

> ไฟล์นี้ใช้ภายในกลุ่มเท่านั้น **ไม่ต้องใส่ใน zip ที่ส่งอาจารย์**

---

## ส่วนที่ 0: โครงสร้าง repo และสถานะงานที่ต้องส่ง (ส่ง 8 ธ.ค. เป็น .zip ตั้งชื่อตามรหัส 3 ตัวท้ายของสมาชิก)

```text
(repo)
├── README.md                 หน้าแรกของ repo บน GitHub (ไม่ส่ง)
├── README-FOR-FRIEND.md      ไฟล์นี้ (ไม่ส่ง)
└── Skygarden-Project/        งานที่ส่งทั้งหมดอยู่ในโฟลเดอร์นี้
    ├── README.md             ข้อ 2 คู่มืออธิบายการทำงาน
    ├── src/ test/ resources/ tools/ build.ps1 skygarden.jar   ข้อ 1 โค้ดทั้งหมด
    ├── docs/                 UML.md, UI-DESIGN.md, images/ (ข้อ 8 บางส่วน)
    ├── dataset/              ข้อ 3 (เกมนี้ไม่มี dataset มีไฟล์อธิบายไว้)
    └── references/           ข้อ 7 รายการเอกสารอ้างอิง (README.md) ไฟล์ PDF ไม่ได้อยู่บน GitHub (ติดลิขสิทธิ์) อยู่ในเครื่องคนรวมงาน
```

| ข้อ | สิ่งที่ต้องส่ง | สถานะ |
| --- | --- | --- |
| 1 | ไฟล์โค้ดทั้งหมด | มีแล้ว `Skygarden-Project/` (ไม่มี AI จึงไม่มีไฟล์โมเดล) |
| 2 | README อธิบายการทำงาน | มีแล้ว `Skygarden-Project/README.md` |
| 3 | Dataset | มีไฟล์อธิบายว่าไม่มี `Skygarden-Project/dataset/README.md` |
| 4 | รูปเล่ม (.doc + .pdf) | **ยังไม่มี** กำลังทำ (ใช้ส่วนที่ 3 ด้านล่างช่วยได้) |
| 5 | ไฟล์นำเสนอ (.ppt + .pdf) | **ยังไม่มี** |
| 6 | คลิปนำเสนอ + demo (.mp4) | **ยังไม่มี** |
| 7 | เปเปอร์/เอกสารอ้างอิง | มีแล้ว `Skygarden-Project/references/` |
| 8 | รูปภาพทั้งหมดขนาดเต็ม | มีบางส่วน: `Skygarden-Project/docs/images/` (class diagram + screenshot 4 รูป) ภาพอื่นที่ใช้ในเล่มให้เพิ่มตอนทำเล่ม |

## ส่วนที่ 1: วิธีเปิดเล่นและทดสอบเกม (สำหรับทดลองเล่น + แคปภาพลงเล่ม)

### ข้อกำหนดเครื่อง
- ติดตั้ง **Java 17 ขึ้นไป** (เช็กใน PowerShell ด้วย `java -version`)

### เปิดเล่นเกมทันที
เปิด PowerShell ในโฟลเดอร์ `Skygarden-Project` แล้วรัน:
```powershell
java -jar .\skygarden.jar
```

### ปุ่มควบคุมทั้งหมด
| ปุ่ม | หน้าที่ |
| --- | --- |
| `A` / `D` หรือ `←` / `→` | เดินซ้าย / ขวา |
| `Space` (แตะสั้น / กดค้าง) | กระโดดเตี้ย / กระโดดสูง (และกดซ้ำกลางอากาศเมื่อเก็บขนนกสีฟ้า) |
| `Enter` | เลือกเมนู / หลังแพ้กดเพื่อเล่นต่อจากธงเช็กพอยต์ล่าสุด |
| `M` | เปิด / ปิดเสียงเพลง BGM และเสียงเอฟเฟกต์ |
| `Esc` | พักเกม (Pause) / ข้ามคัตซีน |
| `F1` | เปิดหน้าวิธีเล่น (How to play) |
| `R` | เริ่มด่านใหม่ทันที |

### รายการจุดทดสอบที่ควรลองเล่นและแคปภาพลงบทที่ 4
1. **หน้า Title Screen:** แสดงภาพ Key Art เรือนกระจกลอยฟ้า ปุ่ม `Start run` และ `How to play`
2. **คัตซีนเปิดเรื่อง (~10 วินาที):** ท่านผู้เฒ่าเรือนกระจกขอร้องให้ไปช่วยเจ้าหญิงฟลอร่าที่ถูกมังกรพ่นไฟขังไว้ในกรงคริสตัล
3. **Act 1 — Sunlit Meadow:** ทดสอบควันกระโดด/ควันลงพื้น "ตุ๊บ", การเหยียบด้วงชาร์จ (`!`), สปริงหน้าผาสูง 5 ช่อง, ขนนกกระโดดกลางอากาศ และนกบินโฉบ
4. **Act 2 — Overgrown Canopy + Boss 1:** เถาวัลย์ห้อย + หิ่งห้อย, ห้องสวิตช์กลับแรงโน้มถ่วง (เดินบนเพดานหลบหนามเพดาน), Anime Boss Cut-In และสู้ **Goliath Stag King (2 HP)**
5. **Act 3 — Scorched Sunset Terrace + Boss 2:** พื้นซากโบราณสีอำพัน, เซ็นติเนลยิงลำแสงพลาสมา, Anime Boss Cut-In และสู้ **Solar Valkyrie (3 HP)**
6. **Act 4 — Volcanic Dragon Lair + Final Boss 3:** สะพานแตกร้าวเหนือ **บ่อลาวาเดือดปะทุ**, Anime Boss Cut-In และสู้ **Emberroot Fire Dragon (3 HP)** ด้วยสปริง/แพลตฟอร์ม -> กรงคริสตัลแตก -> ช่วย **เจ้าหญิงฟลอร่า (Princess Flora)** -> หน้าชนะพร้อม **RANK S / A / B** (S = ผ่านโดยไม่ตายเลย, A = เล่นต่อจากธง 1–2 ครั้ง, B = มากกว่า 2 ครั้ง)
7. **การทดสอบอัตโนมัติ (Automated Acceptance Test):** รันคำสั่งด้านล่างใน PowerShell (ในโฟลเดอร์ `Skygarden-Project`) เพื่อยืนยันว่าคอมไพล์ผ่านแบบ `-Xlint:all -Werror` และเทสต์ 9 กลุ่มใน `GameAcceptance.java` ผ่านครบ รวมถึงบอทที่เล่นจบทั้ง 3 บอสและ 4 ภูมิประเทศ ผลที่ได้ตอนตรวจล่าสุด (5 ธ.ค. 2569, JDK 21 และ 27) คือ `Full 3-boss route: 121.8 seconds, 53 seeds, 8 stomps, 3 hearts, score 1230` ตามด้วยบรรทัด `PASS: ...` ถ้าจะใส่ผลลงเล่ม ให้รันเองแล้วแคปหน้าจอจริง:
   ```powershell
   powershell -ExecutionPolicy Bypass -File .\build.ps1 -Verify
   ```

*(หมายเหตุ: ในโฟลเดอร์ `Skygarden-Project/docs/images/screenshots/` มีภาพแคปคมๆ 4 ภาพเตรียมไว้ให้แปะลงรูปเล่มได้เลย ได้แก่ `gameplay-meadow.png`, `biome-volcanic-lava.png`, `boss-dragon-cutin.png`, และ `victory-princess.png`)*

---

## ส่วนที่ 2: ข้อมูลทางเทคนิคทั้งหมดของโปรเจกต์ (สำหรับโยนให้ AI เขียนรูปเล่ม)

### ข้อมูลทั่วไป
- **ชื่อโครงงาน:** Skygarden: Cloudroot Run
- **ประเภท:** เกม 2D Platformer แนว Botanical Art Nouveau Pixel Art
- **ภาษาและเครื่องมือ:** Java 17, Java Swing / AWT (`Graphics2D`, Fixed-Timestep 60 FPS Game Loop), `javax.sound.sampled` (สังเคราะห์เพลง BGM 16-bit และ 21 SFX แบบ Zero-Dependency), Python + Pillow (สคริปต์จัดการ Sprite Atlas)
- **ขนาดด่าน:** 1 ด่านต่อเนื่อง 4 บท (4 Biomes) ความยาว 576 ช่องไทล์ (18,432 พิกเซล), 5 จุดเช็กพอยต์, 3 แกนพลัง (Power Cores), 3 บอสหลายหลอดเลือด

### โครงสร้าง OOP 4 เสาหลัก (35 ไฟล์ในแพ็กเกจ `skygarden`: 26 คลาส, 3 abstract class, 1 interface, 4 record, 1 enum)

1. **Encapsulation (การห่อหุ้มข้อมูล):**
   - `Player.java`: ซ่อนฟิลด์ `health`, `immunityTicks`, `hurtTicks`, `featherTicks`, `coyoteTicks`, `jumpBufferTicks`, `shield` เป็น `private` ทั้งหมด อนุญาตให้เปลี่ยนสถานะผ่านเมธอดควบคุม (`takeDamage()`, `equipFeather()`, `equipShield()`, `restoreHealth()`) เพื่อป้องกันค่าผิดเพี้ยน
   - `Actor.java`, `Enemy.java`, `BossEnemy.java`: ซ่อนพิกัด ความเร็ว พลังชีวิตบอส และตัวจับเวลาอมตะไว้ภายในคลาส
   - `CourseLayout.java`: แผนที่ด่านและรายการศัตรูเป็น `private` คลาสอื่นอ่านได้ผ่าน `tile()`, `platform()`, `enemies()` ฯลฯ ซึ่งคืนลิสต์ที่แก้ไม่ได้
2. **Inheritance (การสืบทอดแบบหลายระดับ — Multi-Level Inheritance):**
   - ลำดับชั้นคลาส:
     - `Actor` (`abstract class`: พิกัด, ความเร็ว, กรอบชน `Rect`, แรงโน้มถ่วง, การกลับแรงโน้มถ่วง)
       - `Player` (ควบคุมตัวเอก, Coyote Time, Jump Buffering, Variable Jump Height, โล่, ขนนก)
       - `Enemy` (`abstract class implements Stompable`: ลาดตระเวน, ระบบโต้ตอบผู้เล่น `reactToPlayer()`, `usesGravity()`, `pollSound()`, หน้าตาของตัวเอง `sprite()`)
         - `WalkerEnemy` (Horned Charger Beetle: แยกเขี้ยว `!` แล้วพุ่งชาร์จความเร็วสูง)
         - `HopperEnemy` (Fanged Briar Chomper: อ้าปากเขี้ยวกระโจนงับตามทิศผู้เล่น)
         - `PuffPlant` (ต้นไม้พ่นสปอร์พิษ และต้นไม้ยิงสปอร์ม่วงเปิดสวิตช์แรงโน้มถ่วง)
         - `SwoopBirdEnemy` (Sky-Shrike: บินไร้แรงโน้มถ่วง กรีดร้อง `!` แล้วพุ่งโฉบเป็นโค้งพาราโบลา)
         - `BeamSentinelEnemy` (Arcane Solar-Lotus: ลอยชาร์จเส้นเลเซอร์เล็งเป้าแล้วยิงลำแสงพลาสมา)
         - `BossEnemy` (`abstract class`: ระบบเลือดหลายหลอด `hp/maxHp`, ช่วงอมตะหลังโดนเหยียบ, โหมดโกรธ `enraged()`, ชื่อ/ฉายา/คำท้าทายสำหรับ Anime Cut-In)
           - `StagKingBoss` (Boss 1 — 2 HP: คำรามชาร์จชนกำแพงจนมึนงง เปิดจังหวะเหยียบ)
           - `SolarValkyrieBoss` (Boss 2 — 3 HP: บินยิงชุดพลาสมา + โฉบต่ำ)
           - `EmberDragonBoss` (Final Boss 3 — 3 HP: มังกรพ่นไฟ 3–4 ลูกต่อเนื่อง + บินกวาด + หอบเหนื่อยให้เหยียบหัว)
3. **Polymorphism (พหุสัณฐาน):**
   - `Level.java` เก็บศัตรูและบอสทั้ง 8 คลาสลูกไว้ใน `List<Enemy>` เดียวกัน แล้วเรียกเมธอด `reactToPlayer()`, `updateBehavior()`, `usesGravity()`, `kicksUpDust()`, `resetAttack()` แบบ Polymorphic โดยไม่ต้องเขียนเงื่อนไขแยกทีละชนิด
   - `SceneRenderer.java` วาดศัตรูทุกชนิดด้วยเมธอดเดียว โดยถาม `enemy.sprite()` ว่าต้องวาดรูปไหน ขนาดเท่าไร (คืนเป็น record `SpriteSpec`) จึงไม่มี `if (enemy instanceof ...)` ไล่ทีละชนิด เพิ่มศัตรูใหม่ได้โดยไม่ต้องแก้โค้ดวาด
4. **Abstraction (นามธรรม):**
   - `Stompable` (Interface) กำหนดสัญญา 3 เมธอด `canBeStomped()`, `onStomp()`, `bounceStomper()` ให้ `CollisionSystem.java` เรียกใช้เมื่อเท้าผู้เล่นตัดผ่านขอบบนของเป้าหมาย โดยขั้นตอนเหยียบใน `CollisionSystem` เรียกผ่าน interface นี้อย่างเดียว ศัตรูทั่วไปจะพ่ายแพ้ทันทีใน 1 ครั้ง ส่วน `BossEnemy` จะ override ให้ลด HP, เข้าช่วงอมตะ (ระหว่างนี้ `canBeStomped()` เป็น false), เข้าโหมด Enrage และเด้งผู้เล่นด้วย `bossBounce()`
   - Template Method pattern ใน `BossEnemy`: `onStomp()` (final) คุมขั้นตอนลดเลือดแล้วเรียก `onDamaged()` และ `resetAttack()` (final) คุมการรีเซ็ตแล้วเรียก `resetBossState()` ซึ่งบอสแต่ละตัวเขียนเอง

### รายชื่อคลาสสำคัญอื่นๆ ในระบบ
- **Core & Physics:** `Skygarden.java` (Entry point + JFrame), `Level.java` (World simulation & state), `CollisionSystem.java` (AABB tile collision + swept stomp detection), `Rect.java` (Immutable bounding box record)
- **Level & Mechanics:** `CourseLayout.java` (4-Act map + 3 Boss Arenas), `CourseGoals.java` (3 Power Cores & barrier gates), `GravityGate.java` (Ceiling gravity-flip chamber), `SpringPad.java` (4-frame animated springboard), `CrumbleBridge.java` (Collapsing bridge state machine), `SporeField.java` (Spores, Energy Bolts, Dragon Fireballs), `Pickup.java` (Seed, Feather, Shield), `Checkpoint.java` (5 checkpoints)
- **Graphics, VFX, UI & Audio:** `GamePanel.java` (Controller: keyboard/mouse input, fixed-timestep 60 FPS loop, page flow, Anime Boss Cut-In trigger), `SceneRenderer.java` (View: 4-Biome atmosphere, world & enemy drawing, 10s Intro Cutscene), `SpriteSpec.java` (record: how an enemy is drawn), `Biome.java` (enum of the 4 acts and their start columns), `GameUi.java` (Art Nouveau HUD, Low-health pulse, Feather drain bar, Journey strip, Boss HP Bar, Rank S/A/B Victory screen; the rank itself is computed by `Level.rank()`), `GameImages.java` (Sprite & Atlas loader), `SpriteAnimator.java` (Player state animation), `VisualEffect.java` & `StompImpact.java` (Jump dust, Landing thud, Air-jump ring, Sparkle, Stomp burst), `SoundEngine.java` (Real-time procedural 16-bit 4-track BGM + 21 PCM SFX)
- **Testing:** `test/skygarden/GameAcceptance.java` (Automated unit + full 3-boss route bot simulation)

---

## ส่วนที่ 3: Prompt สำเร็จรูปสำหรับโยนให้ AI ช่วยทำรูปเล่มส่งอาจารย์

**วิธีใช้:**
1. ให้ AI เข้าถึงไฟล์ทั้ง repo ถ้าทำได้ (เช่นลิงก์ GitHub, หรือ Claude/ChatGPT ที่อ่านโฟลเดอร์ได้) ถ้าทำไม่ได้ให้อัปโหลดอย่างน้อย: ไฟล์นี้, `Skygarden-Project/README.md`, `Skygarden-Project/docs/UML.md`, `Skygarden-Project/docs/UI-DESIGN.md`, `Skygarden-Project/docs/images/class-diagram.png`, `Skygarden-Project/dataset/README.md`, `Skygarden-Project/references/README.md` และไฟล์ `.java` ทั้งหมดใน `Skygarden-Project/src/skygarden/` กับ `Skygarden-Project/test/skygarden/`
2. ก๊อปปี้ Prompt ด้านล่างไปวางทั้งก้อน
3. ตรวจทุกจุดที่ AI เขียนว่า `[ต้องเติม: ...]` แล้วเติมด้วยข้อมูลจริงของกลุ่ม (ชื่อสมาชิก รหัส ภาพที่แคปเอง ผลที่รันเอง)

```text
คุณคือผู้ช่วยเขียนรายงานโครงงานวิชา CSS232 Object-Oriented Programming (Java) เป็นภาษาไทยแบบทางการ อ่านง่าย ไม่ใช้คำโฆษณาเกินจริง

งาน: เขียนเนื้อหารูปเล่มรายงานของโปรเจกต์เกม "Skygarden: Cloudroot Run" (Java 17 + Swing, เกม 2D platformer) จากไฟล์ของโปรเจกต์ที่ให้ไว้เท่านั้น

กฎที่ต้องทำตามทุกข้อ:

ขั้นที่ 1 อ่านก่อนเขียน
1. อ่านไฟล์ที่ได้รับให้ครบทุกไฟล์ก่อนเริ่มเขียน ได้แก่ README-FOR-FRIEND.md, Skygarden-Project/README.md, docs/UML.md, docs/UI-DESIGN.md, ภาพ class diagram, dataset/README.md, references/README.md, ไฟล์ .java ทุกไฟล์ใน src/skygarden และ test/skygarden
2. ถ้าไฟล์ใดในรายการนี้ไม่ได้แนบมาหรือเปิดไม่ได้ ให้บอกชื่อไฟล์นั้นก่อน และห้ามเดาเนื้อหาของไฟล์นั้น

ขั้นที่ 2 ตรวจว่าอะไรมีแล้ว อะไรยังไม่มี (ส่งผลขั้นนี้ให้ดูก่อนเขียนเล่ม)
3. ทำตารางตรวจ: แต่ละหัวข้อของเล่ม (ทุกหัวข้อย่อยใน 5 บทด้านล่าง) มีข้อมูลรองรับอยู่ในไฟล์ไหน บรรทัดหรือคลาสไหน
4. หัวข้อที่ไม่มีข้อมูลในไฟล์ (เช่น ชื่อสมาชิก รหัสนักศึกษา ชื่ออาจารย์ ที่มาของโครงงานในมุมของกลุ่ม ปัญหาที่เจอระหว่างทำ ภาพที่ยังไม่มีไฟล์) ให้ระบุในตารางว่า "ไม่มีข้อมูล" แล้วรอให้กลุ่มตอบ

ขั้นที่ 3 เขียนเล่มโดยห้ามเสกข้อมูล
5. ชื่อคลาส เมธอด ฟิลด์ ตัวเลข (จำนวนคลาส, HP บอส, จำนวนช่อง, ความเร็ว, คะแนน) และพฤติกรรมของเกม ต้องตรงกับโค้ดหรือเอกสารในไฟล์เท่านั้น ถ้าเอกสารกับโค้ดขัดกัน ให้ยึดโค้ด และบอกจุดที่ขัด
6. ห้ามแต่งข้อมูลที่ไม่มีในไฟล์ ทั้งผลทดสอบ ตัวเลขสถิติ ผลสำรวจผู้ใช้ ความคิดเห็นผู้เล่น ฟีเจอร์ที่เกมไม่มี เครื่องมือที่ไม่ได้ใช้ และเอกสารอ้างอิง ถ้าจำเป็นต้องมีแต่ไม่มีข้อมูล ให้เขียนว่า [ต้องเติม: อธิบายว่าต้องใส่อะไร] แทน
7. ผลการทดสอบ: ใช้เฉพาะเทสต์ที่มีจริงใน test/skygarden/GameAcceptance.java (9 กลุ่มที่เรียกใน main) และผลลัพธ์ตามที่ README-FOR-FRIEND.md ส่วนที่ 1 ข้อ 7 บันทึกไว้ ตารางผลทดสอบให้เขียนจากเงื่อนไขใน check(...) ของแต่ละกลุ่ม ห้ามเพิ่มเทสต์ที่ไม่มี
8. ตัวอย่างโค้ดในเล่ม: คัดลอกจากไฟล์จริงเท่านั้น ระบุชื่อไฟล์และชื่อเมธอดทุกครั้ง ห้ามเขียนโค้ดใหม่หรือย่อจนความหมายเปลี่ยน
9. ภาพ: อ้างเฉพาะไฟล์ภาพที่มีจริงใน Skygarden-Project/docs/images/ (class-diagram.png และ screenshots/ 4 ไฟล์) ภาพอื่นที่ควรมี (เช่น หน้าจอแต่ละ Act, หน้าแพ้, ผลรันเทสต์) ให้เขียนตำแหน่งว่า [ภาพ: ต้องแคปเพิ่ม - อธิบายว่าแคปหน้าไหน]
10. เอกสารอ้างอิง: ใช้เฉพาะรายการใน references/README.md และอ้างตรงตามที่เขียนไว้ว่าแต่ละรายการเกี่ยวกับส่วนไหนของโค้ด ห้ามเพิ่มเอกสารอ้างอิงที่ไม่มีในรายการ
11. หลัก OOP และ UML ให้อธิบายตามที่โค้ดทำจริง: Encapsulation, Inheritance (Actor -> Enemy -> BossEnemy -> บอส 3 ตัว), Polymorphism (List<Enemy>, sprite()), Abstraction (interface Stompable), การแบ่ง Model/View/Controller และ Template Method ใน BossEnemy ถ้าจะบอกข้อจำกัด ให้ใช้ข้อจำกัดที่มีจริง เช่น ฉากเปิดตัวบอสใน GameUi ยังเลือกภาพด้วย instanceof
12. ถ้าไม่แน่ใจข้อมูลใด ให้ถามก่อน อย่าเขียนให้ฟังดูน่าเชื่อถือโดยไม่มีที่มา

โครงเล่ม 5 บท:
- บทที่ 1 บทนำ: ที่มาและความสำคัญ, วัตถุประสงค์, ขอบเขตของระบบ (4 ภูมิประเทศ, 3 บอส, คัตซีน, ระบบเสียง, หลัก OOP), ประโยชน์ที่คาดว่าจะได้รับ
- บทที่ 2 ทฤษฎีและเทคโนโลยีที่เกี่ยวข้อง: Java 17 และ Swing/AWT, OOP 4 หลัก, game loop แบบ fixed timestep, การชนแบบ AABB และ swept, state machine, MVC, Template Method (อ้างอิงจาก references เท่านั้น)
- บทที่ 3 การวิเคราะห์และออกแบบระบบ: สถาปัตยกรรม (Model/View/Controller), class diagram (ใช้ภาพ class-diagram.png และอธิบายตาม docs/UML.md), การออกแบบด่าน 4 Biomes และลานบอส 3 ตัว, ระบบเสียง SoundEngine, การออกแบบ GUI/HUD (จาก docs/UI-DESIGN.md)
- บทที่ 4 ผลการดำเนินงานและการทดสอบ: หน้าจอการทำงานหลัก (วางภาพที่มีจริง และใส่ [ภาพ: ต้องแคปเพิ่ม] ตรงที่ยังไม่มี), ตัวอย่างโค้ดที่แสดง OOP แต่ละหลัก, ตารางผลการทดสอบตามกฎข้อ 7
- บทที่ 5 สรุปผลและข้อเสนอแนะ: สรุปตามวัตถุประสงค์, ปัญหาและแนวทางแก้ไข ([ต้องเติม] ถ้าไม่มีข้อมูลในไฟล์), แนวทางพัฒนาต่อ

รูปแบบผลลัพธ์: เริ่มจากตารางตรวจในขั้นที่ 2 ก่อน แล้วเขียนทีละบท มีหัวข้อย่อยและตารางที่นำไปจัดใน Microsoft Word ได้ทันที ท้ายแต่ละบทให้สรุปรายการ [ต้องเติม] ทั้งหมดของบทนั้น
```
