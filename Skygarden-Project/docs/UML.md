# แผนภาพคลาส UML · Skygarden

ภาพเต็มครบทั้ง 35 คลาสพร้อมคำอธิบายสัญลักษณ์อยู่ที่ [images/class-diagram.svg](images/class-diagram.svg) (หรือ [PNG](images/class-diagram.png)) ส่วนแผนภาพด้านล่างเป็นฉบับย่อที่ GitHub / VS Code แสดงผลจากข้อความได้เลย

```mermaid
classDiagram
    direction TB

    class Stompable {
        <<interface>>
        +canBeStomped() boolean
        +onStomp() void
        +bounceStomper(player : Player) void
    }

    class Actor {
        <<abstract>>
        -x : double
        -y : double
        -width : int
        -height : int
        -velocityX : double
        -velocityY : double
        -grounded : boolean
        -gravityDirection : int
        ~bounds() Rect
        ~centerX() double
        ~applyGravity() void
        ~launch(speed : double) void
    }

    class Player {
        ~MAX_HEALTH : int$
        -health : int
        -immunityTicks : int
        -featherTicks : int
        -shield : boolean
        ~updateControls(direction : int, jumpPressed : boolean, jumpHeld : boolean) JumpAction
        ~takeDamage(sourceCenter : double) boolean
        ~bounce(enemyTop : double) void
        ~bossBounce(bossTop : double, bossCenterX : double) void
    }

    class Enemy {
        <<abstract>>
        -defeated : boolean
        -direction : int
        -left : double
        -right : double
        ~updateBehavior() void*
        ~spriteFrame(tick : long) int*
        ~sprite() SpriteSpec*
        ~reactToPlayer(player : Player, field : SporeField) void
        ~usesGravity() boolean
        ~hurtFlashing() boolean
        ~kicksUpDust() boolean
        +canBeStomped() boolean
        +onStomp() void
        +bounceStomper(player : Player) void
    }

    class BossEnemy {
        <<abstract>>
        -title : String
        -maxHp : int
        -hp : int
        -hurtTicks : int
        ~enraged() boolean
        +canBeStomped() boolean
        +onStomp() void
        +bounceStomper(player : Player) void
        ~hurtFlashing() boolean
        ~resetAttack() void
        ~onDamaged() void*
        ~resetBossState() void*
    }

    class WalkerEnemy {
        -state : State
        ~updateBehavior() void
        ~kicksUpDust() boolean
        ~sprite() SpriteSpec
    }
    class HopperEnemy {
        -waitTicks : int
        ~updateBehavior() void
        ~sprite() SpriteSpec
    }
    class PuffPlant {
        -gatePlant : boolean
        ~updateBehavior() void
        ~sprite() SpriteSpec
    }
    class SwoopBirdEnemy {
        -state : State
        ~updateBehavior() void
        ~sprite() SpriteSpec
    }
    class BeamSentinelEnemy {
        -chargeTicks : int
        ~updateBehavior() void
        ~chargeRatio() double
        ~sprite() SpriteSpec
    }
    class StagKingBoss {
        -state : State
        ~kicksUpDust() boolean
        ~onDamaged() void
        ~resetBossState() void
        ~sprite() SpriteSpec
    }
    class SolarValkyrieBoss {
        -state : State
        ~onDamaged() void
        ~resetBossState() void
        ~sprite() SpriteSpec
    }
    class EmberDragonBoss {
        -state : State
        ~onDamaged() void
        ~resetBossState() void
        ~sprite() SpriteSpec
    }

    class SpriteSpec {
        <<record>>
        sheet : Sheet
        width : int
        height : int
        onGround : boolean
        facing : Facing
        trailBack : int
        trailLag : double
        offsetX : int
    }

    class Level {
        -course : CourseLayout
        -player : Player
        -enemies : List~Enemy~
        -continues : int
        ~update(direction : int, jumpPressed : boolean, jumpHeld : boolean) void
        ~continueFromCheckpoint() boolean
        ~activeBoss() BossEnemy
        ~score() int
        ~rank() String
    }

    class CourseLayout {
        -tiles : boolean[][]
        -enemies : List~Enemy~
        ~tile(row : int, column : int) boolean
        ~enemies() List~Enemy~
        ~bosses() List~BossEnemy~
    }

    class CollisionSystem {
        ~move(actor : Actor, level : Level) void$
        ~resolveEnemies(player : Player, previousPlayer : Rect, approachSpeed : double, enemies : List~EnemyMotion~) boolean$
        -stomp(player : Player, target : Stompable) void$
    }

    class GamePanel {
        -level : Level
        -page : Page
        -handleKey(code : int) void
        -pulse() void
        #paintComponent(graphics : Graphics) void
    }

    class SceneRenderer {
        ~drawRun(canvas : Graphics2D, level : Level, playerFrame : int) void
        ~drawIntroCutscene(canvas : Graphics2D, level : Level, cutsceneTick : int) void
        -drawEnemy(canvas : Graphics2D, enemy : Enemy, camera : int) void
    }

    class GameUi {
        ~buttons(page : Page, level : Level) List~Button~
        ~draw(canvas : Graphics2D, page : Page, level : Level, selected : int, titleArtwork : boolean, muted : boolean) void
    }

    Actor <|-- Player
    Actor <|-- Enemy
    Stompable <|.. Enemy
    Enemy <|-- WalkerEnemy
    Enemy <|-- HopperEnemy
    Enemy <|-- PuffPlant
    Enemy <|-- SwoopBirdEnemy
    Enemy <|-- BeamSentinelEnemy
    Enemy <|-- BossEnemy
    BossEnemy <|-- StagKingBoss
    BossEnemy <|-- SolarValkyrieBoss
    BossEnemy <|-- EmberDragonBoss

    Level "1" *-- "1" CourseLayout
    Level "1" *-- "1" Player
    Level *-- CourseGoals
    Level *-- GravityGate
    Level *-- SporeField
    CourseLayout "1" *-- "0..*" Enemy
    CourseLayout "1" *-- "0..*" Pickup
    CourseLayout "1" *-- "0..*" SpringPad
    CourseLayout "1" *-- "1..*" Checkpoint
    CourseLayout "1" *-- "0..*" CrumbleBridge
    CourseLayout ..> Biome : act start columns

    Enemy ..> SpriteSpec : sprite()
    Enemy ..> SporeField : fires projectiles
    CollisionSystem ..> Stompable : stomp()
    CollisionSystem ..> Actor : move()
    CollisionSystem ..> Player : takeDamage()
    Level ..> CollisionSystem : uses

    Skygarden ..> GamePanel : creates
    GamePanel "1" *-- "1" Level
    GamePanel *-- SceneRenderer
    GamePanel *-- GameUi
    GamePanel *-- SoundEngine
    GamePanel *-- SpriteAnimator
    GamePanel *-- GameImages
    SceneRenderer --> GameImages
    SceneRenderer --> GameUi
    SceneRenderer ..> Biome : biome per column
    Level ..> SoundEngine : queues Sfx ids
    SceneRenderer ..> Level : reads only
    GameUi ..> Level : reads only
```

## วิธีอ่านสัญลักษณ์

- ชื่อสมาชิกเขียนแบบ UML คือ `ชื่อ : ชนิด` และ `เมธอด(พารามิเตอร์ : ชนิด) ชนิดที่คืน`
- เครื่องหมายหน้าชื่อบอกการมองเห็น: `-` private, `+` public, `#` protected, `~` package (ใช้ได้แค่ในแพ็กเกจ `skygarden`)
- `*` ท้ายเมธอด = abstract method (คลาสลูกต้องเขียนเอง), `$` = static
- `<<interface>>`, `<<abstract>>`, `<<record>>` บอกชนิดของคลาส
- เส้นทึบหัวสามเหลี่ยม = การสืบทอด (inheritance), เส้นประหัวสามเหลี่ยม = การนำ interface ไปใช้ (realization)
- เพชรทึบ = composition (เจ้าของสร้างและคุมอายุของอีกคลาส เช่น `CourseLayout` สร้างศัตรูทั้งหมดของด่าน), ตัวเลขที่ปลายเส้นคือ multiplicity
- เส้นประหัวลูกศร = dependency (แค่เรียกใช้หรือรับเป็นพารามิเตอร์), เส้นทึบหัวลูกศร = association

ฝั่งซ้ายของภาพคือข้อมูลและกติกาเกม (model) ซึ่งไม่ import Swing/AWT เลย (ส่งออกแค่ข้อมูลกลางๆ เช่นรหัสเสียง `SoundEngine.Sfx` และ `VisualEffect`) ส่วน `SceneRenderer` และ `GameUi` (view) อ่าน `Level` อย่างเดียว ไม่แก้ค่า และ `GamePanel` (controller) เป็นตัวเดียวที่สั่งให้ model เปลี่ยน เช่น `level.update()` และ `continueFromCheckpoint()`
