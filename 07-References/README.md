# เอกสารอ้างอิง · Skygarden: Cloudroot Run

รายการนี้แบ่งเป็น 2 ส่วน กลุ่มแรกคือแหล่งที่โปรเจกต์อ้างไว้ตั้งแต่ต้นใน `docs/UI-DESIGN.md` กลุ่มที่สองคือเอกสารที่อธิบายหลักการและเทคนิคที่โค้ดใช้จริง แต่ละรายการบอกว่าเกี่ยวกับส่วนไหนของโค้ด รายการที่มีไฟล์ PDF มีชื่อไฟล์กำกับไว้ (ไฟล์ PDF อยู่ใน zip ที่ส่งอาจารย์ แต่ไม่ได้อัปขึ้น GitHub เพราะเป็นเอกสารมีลิขสิทธิ์) ส่วนรายการที่เป็นหนังสือ วิดีโอ หรือเว็บที่ไม่อนุญาตให้ดาวน์โหลดอัตโนมัติ มีแค่ข้อมูลอ้างอิงและลิงก์

## 1. แหล่งอ้างอิงด้านการออกแบบ UI (อ้างไว้ใน docs/UI-DESIGN.md)

1. Yacht Club Games. *Shovel Knight: Shovel of Hope Instruction Manual.* https://www.yachtclubgames.com/blog/shovel-knight-shovel-of-hope-instruction-manual/
   ไฟล์: `YachtClubGames-Shovel-Knight-Instruction-Manual.pdf`
   ใช้กับ: การจัด HUD ขนาดเล็กให้อ่านได้ระหว่างหลบอุปสรรค (`GameUi`)
2. SEGA. *Sonic Mania* (หน้าเกมบน Steam). https://store.steampowered.com/app/584400/SONIC_MANIA/
   ใช้กับ: ตำแหน่งคงที่ของคะแนน เวลา และของสะสมบนหน้าจอ (`GameUi`)
3. Maddy Makes Games. *Celeste* (เว็บไซต์ทางการ). https://www.celestegame.com/
   ใช้กับ: แนวคิดเป้าหมายปลายทางของการเดินทางในภาพเปิดเกม (หน้า Title)

## 2. หลักการออกแบบเชิงวัตถุ (OOP / SOLID / Design Patterns / MVC)

4. Martin, R. C. (2000). *Design Principles and Design Patterns.* Object Mentor.
   ไฟล์: `Martin-2000-Design-Principles-and-Design-Patterns.pdf`
   ใช้กับ: หลัก Open-Closed และ Dependency Inversion ที่ใช้ตอนเอา `instanceof` ออก (ศัตรูแต่ละตัวบอกหน้าตาของตัวเองผ่าน `sprite()`, `CollisionSystem` เรียกผ่าน interface `Stompable`) และหลัก Single Responsibility ที่ใช้แยก `SceneRenderer` ออกจาก `GamePanel`
5. Reenskaug, T. (1979). *Models – Views – Controllers.* Technical note, Xerox PARC, 10 December 1979. https://zenodo.org/records/3676092
   ไฟล์: `Reenskaug-1979-Models-Views-Controllers.pdf`
   ใช้กับ: การแบ่งหน้าที่ Model (`Level` และศัตรู) / View (`SceneRenderer`, `GameUi`) / Controller (`GamePanel`)
6. Gamma, E., Helm, R., Johnson, R., & Vlissides, J. (1994). *Design Patterns: Elements of Reusable Object-Oriented Software.* Addison-Wesley. (หนังสือ)
   ใช้กับ: Template Method pattern ใน `BossEnemy` (`onStomp()` และ `resetAttack()` เป็น `final` แล้วเรียก `onDamaged()` / `resetBossState()` ที่บอสแต่ละตัวเขียนเอง)
7. Nystrom, R. (2014). *Game Programming Patterns* บท "State". Genever Benning. https://gameprogrammingpatterns.com/state.html
   ไฟล์: `Nystrom-2014-Game-Programming-Patterns-State.pdf`
   ใช้กับ: state machine ของศัตรูและบอสที่เขียนด้วย `enum State` + `switch` (`WalkerEnemy`, `SwoopBirdEnemy`, `StagKingBoss`, `SolarValkyrieBoss`, `EmberDragonBoss`)
## 3. เทคนิคการเขียนเกม (game loop, การชน, การควบคุมตัวละคร)

8. Fiedler, G. (2004). *Fix Your Timestep!* Gaffer On Games. https://gafferongames.com/post/fix_your_timestep/
   ไฟล์: `Fiedler-2004-Fix-Your-Timestep.pdf`
   ใช้กับ: game loop แบบ fixed timestep ที่สะสมเวลา (accumulator) แล้วอัปเดตเกมทีละ 1/60 วินาที ใน `GamePanel.pulse()`
9. Nystrom, R. (2014). *Game Programming Patterns* บท "Game Loop" และ "Update Method". https://gameprogrammingpatterns.com/game-loop.html , https://gameprogrammingpatterns.com/update-method.html
    ไฟล์: `Nystrom-2014-Game-Programming-Patterns-Game-Loop.pdf`, `Nystrom-2014-Game-Programming-Patterns-Update-Method.pdf`
    ใช้กับ: รอบการทำงาน รับปุ่ม → อัปเดต → วาด และการเรียก `updateBehavior()` ของศัตรูทุกตัวผ่าน `List<Enemy>` ใน `Level.update()`
10. *Swept AABB Collision Detection and Response.* GameDev.net (บทความหมายเลข r3084). https://gamedev.net/tutorials/programming/general-and-gameplay-programming/swept-aabb-collision-detection-and-response-r3084
    ใช้กับ: การหาจังหวะที่เท้าผู้เล่นแตะหัวศัตรูภายในเฟรม (swept test) ใน `CollisionSystem.resolveEnemies()`
11. Ericson, C. (2005). *Real-Time Collision Detection.* Morgan Kaufmann. (หนังสือ)
    ใช้กับ: การชนแบบกล่องสี่เหลี่ยมแนวแกน (AABB) ใน `Rect.overlaps()` และ `CollisionSystem.move()`
12. Thorson, M. (2020). *Celeste & Forgiveness.* Maddy Makes Games. https://maddymakesgames.com/articles/celeste_and_forgiveness/
    ใช้กับ: Coyote Time และ Jump Buffering ใน `Player.updateControls()`
13. Pittman, K. (2016). *Math for Game Programmers: Building a Better Jump.* GDC 2016. https://www.gdcvault.com/play/1023559/Math-for-Game-Programmers-Building (วิดีโอ)
    ใช้กับ: Variable Jump Height (แตะสั้นกระโดดเตี้ย กดค้างกระโดดสูง) ใน `Player.updateControls()`
14. Swink, S. (2008). *Game Feel: A Game Designer's Guide to Virtual Sensation.* Morgan Kaufmann. (หนังสือ)
    ใช้กับ: hit-stop, screen shake และเอฟเฟกต์ตอนเหยียบใน `Level` / `VisualEffect`

## 4. เอกสารของภาษาและเครื่องมือ

15. Oracle. *The Java Tutorials: Performing Custom Painting* และหัวข้อย่อย "A Closer Look at the Paint Mechanism". https://docs.oracle.com/javase/tutorial/uiswing/painting/index.html , https://docs.oracle.com/javase/tutorial/uiswing/painting/closer.html
    ไฟล์: `Oracle-Java-Tutorial-Performing-Custom-Painting.pdf`, `Oracle-Java-Tutorial-A-Closer-Look-at-the-Paint-Mechanism.pdf`
    ใช้กับ: การวาดเกมด้วย `paintComponent(Graphics)` และ `Graphics2D`
16. Oracle. *The Java Tutorials: How to Use Swing Timers.* https://docs.oracle.com/javase/tutorial/uiswing/misc/timer.html
    ไฟล์: `Oracle-Java-Tutorial-How-to-Use-Swing-Timers.pdf`
    ใช้กับ: `javax.swing.Timer` ที่ปลุก game loop ใน `GamePanel`
17. Oracle. *Java SE 17 API: Package javax.sound.sampled.* https://docs.oracle.com/en/java/javase/17/docs/api/java.desktop/javax/sound/sampled/package-summary.html
    ใช้กับ: การสังเคราะห์เพลงและเสียงเอฟเฟกต์แบบ PCM ใน `SoundEngine`
18. OpenJDK. *JEP 395: Records.* https://openjdk.org/jeps/395
    ใช้กับ: คลาสข้อมูลที่แก้ค่าไม่ได้ (`Rect`, `Checkpoint`, `StompImpact`, `SpriteSpec`)
19. Pillow (Python Imaging Library fork) Documentation. https://pillow.readthedocs.io/en/stable/
    ใช้กับ: สคริปต์ตัดและจัดภาพ sprite ใน `tools/`
