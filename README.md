# Turbo Stop

Turbo Stop is a local two-player racing game built with JavaFX. Both players share one keyboard and race clockwise around the Pit District night circuit. Choose a vehicle, avoid tires and fuel spills, and time your turbo boosts to finish first.

**Java 21** · **JavaFX 21.0.6** · **Maven** · **JUnit 5**

## Run the game

### IntelliJ IDEA

1. Extract the ZIP. Choose **File → Open** and select the `TurboStopOOP` folder containing `pom.xml`.
2. Under **File → Project Structure → Project**, select **JDK 21** as the project SDK.
3. Allow IntelliJ to load the Maven project. The first run needs an internet connection to download JavaFX and the other dependencies.
4. Open `src/main/java/com/racinggame/racinggame/Launcher.java`. Click the green triangle beside `main` and choose **Run 'Launcher.main()'**.
5. Select **Set up race**, choose a vehicle for each player, select **1–5 laps**, and click **Start race**. The default race lasts three laps.

If the package appears as one item in the Project panel, look for `com.racinggame.racinggame` under `src → main → java`.

### Maven or NetBeans

With Maven installed, run this command from the folder containing `pom.xml`.

```sh
mvn clean javafx:run
```

In NetBeans, choose **File → Open Project**, select the same folder, then press **F6**.

## How to play

| Action | Player 1 | Player 2 |
|---|:---:|:---:|
| Accelerate | W | ↑ |
| Brake, then reverse | S | ↓ |
| Steer left | A | ← |
| Steer right | D | → |
| Pause or resume | Esc | Esc |

Wait for **GO!** and drive clockwise. Cross **CP 01** on the right, **CP 02** at the bottom, and **CP 03** on the left. Cross the checkered line at the top to complete a lap. The display shows each driver's speed, completed laps, and next checkpoint.

The first driver to complete all selected laps wins. If both finish in the same game update, the result is **Dead heat!** The results screen shows the race time and each driver's best completed lap. Select **Rematch** to race again with the same settings or **Garage** to change them.

### Vehicle stats

| Vehicle | Top speed | Acceleration | Handling |
|---|---:|---:|---:|
| Sports Car | 220 km/h | 9/10 | 7/10 |
| Truck | 140 km/h | 5/10 | 4/10 |
| Bike | 180 km/h | 8/10 | 9/10 |

### Track effects

| Track element | What happens | Duration |
|---|---|---:|
| Tire | Speed drops by 60% on impact. The temporary speed limit is 48% of normal top speed. | 1.00 s |
| Fuel spill | Speed drops by 22% on contact. Steering loses grip and the vehicle slides. | 1.40 s |
| Turbo pad | Enter in the direction of the green arrows for an immediate boost, faster acceleration, and a 30% higher top speed. | 1.65 s |

Each driver has a separate effect timer. A new effect replaces the previous one. Staying on a pad does not restart its timer.

## من أين يبدأ الكود؟

نقطة التشغيل هي `Launcher.main()`. السطر التالي يشغّل JavaFX، ثم يستدعي JavaFX الدالة `start(Stage stage)` في كلاس `HelloApplication` لعرض القائمة الرئيسية.

```java
Application.launch(HelloApplication.class, args);
```

| الكلاس | دوره في اللعبة |
|---|---|
| `HelloApplication` | يعرض القائمة الرئيسية وتعليمات اللعب وينقل المستخدم بين الشاشات. |
| `VehicleSelection` | يقرأ اختيار كل لاعب وعدد اللفات، ويعرض رسالة عند وجود خطأ في الإعدادات. |
| `RaceScreen` | ينشئ لاعبين، ويتابع ضغطات الكيبورد والعد التنازلي ووقت السباق والنتيجة. |
| `Driver` | يحتفظ بموقع اللاعب وسرعته واتجاهه وعدد لفاته والتأثير النشط عليه. |
| `Vehicle` | يجمع الخصائص المشتركة بين المركبات، مثل السرعة القصوى والتسارع والتحكم. |
| `Circuit` | يحدد حدود الطريق ونقاط التحقق وأماكن المعوّقات والبوست. |
| `TrackZone` و`TrackEffect` | يحدد الأول موقع العنصر ومساحته، وتعرّف الواجهة الدالة التي تطبّق تأثيره على اللاعب. |
| `TrackView` و`CarArt` | يرسمان الحلبة والمركبات والمؤثرات البصرية. |

### مثال عملي على تعدد الأشكال

عندما تدخل العربية منطقة جديدة، تستدعي الدالة `Driver.checkZones()` السطر التالي.

```java
zone.applyTo(this);
```

كلمة `this` تشير إلى اللاعب الحالي. يحدد نوع الكائن الموجود في `zone` أي تنفيذ من `applyTo` سيعمل.

| نوع الكائن | الدالة التي يستدعيها | النتيجة |
|---|---|---|
| `Tire` | `driver.hitTire()` | تنخفض السرعة. |
| `FuelSpill` | `driver.hitFuelSpill()` | تقل استجابة العربية للدوران. |
| `TurboPad` | `driver.activateTurbo()` | تزيد السرعة إذا دخل اللاعب في اتجاه الأسهم. |

## تطبيق محاضرات البرمجة كائنية التوجه

| المحاضرة | المفهوم | مثال من المشروع |
|---|---|---|
| 01 | OOP | لكل لاعب كائن مستقل من `Driver` يجمع بياناته والدوال التي تتحكم في حركته. |
| 02 | Java Environment | يحدد `pom.xml` إصدار Java ومكتبات JavaFX وكلاس التشغيل. |
| 03 | Classes and Objects | ينشئ `RaceScreen` كائنين من `Driver` باستخدام `new`. |
| 04 | Encapsulation | حقول السرعة والموقع `private`، وتقرأها الشاشة باستخدام `getSpeed()` و`getX()` و`getY()`. |
| 05 | UML | يملك السباق لاعبين، ويرتبط كل لاعب بمركبة. يوضح المخططان العلاقات بين الكلاسات. |
| 06 | Inheritance | يرث `SportsCar` و`Truck` و`Bike` من `Vehicle`، ويمرر كل منها مواصفاته إلى `super(...)`. |
| 07 | Polymorphism | لكل نوع تنفيذ خاص للدالة `draw` باستخدام `@Override`. ويقدم `Driver` مثالًا على تحميل المنشئات بأكثر من صيغة. |
| 08 | ArrayList and Wrapper Classes | تجمع `Circuit.createZones()` عناصر الحلبة في `ArrayList<TrackZone>`، ويستخدم اختيار اللفات `ComboBox<Integer>`. |
| 09 | Abstract Classes and Interfaces | الكلاسان `Vehicle` و`TrackZone` مجردان، ويطبّق `TrackZone` الواجهة `TrackEffect`. |
| 10 | Exception Handling | يرمي منشئ `RaceScreen` استثناء `IllegalArgumentException` عند إدخال إعدادات غير صالحة، وتلتقطه `VehicleSelection.startRace()` لعرض رسالة للمستخدم. |

## UML class diagrams

### Drivers and vehicles

```mermaid
classDiagram
    class Vehicle {
        <<abstract>>
        +getName() String
        +getMaxSpeed() int
    }
    RaceScreen "1" *-- "2" Driver : owns
    Driver --> "1" Vehicle : uses
    Vehicle <|-- SportsCar
    Vehicle <|-- Truck
    Vehicle <|-- Bike
```

### Track elements

```mermaid
classDiagram
    class TrackEffect {
        <<interface>>
        +applyTo(Driver driver) void
    }
    class TrackZone {
        <<abstract>>
        touches(double px, double py, double clearance) boolean
    }
    TrackEffect <|.. TrackZone
    TrackZone <|-- Tire
    TrackZone <|-- FuelSpill
    TrackZone <|-- TurboPad
    Circuit ..> TrackZone : creates
```

## Run the tests

Run the following command from the project root.

```sh
mvn test
```

| Test class | Tests | Coverage |
|---|---:|---|
| `RaceRulesTest` | 5 | Checkpoint order and direction, lap timing, vehicle handling, wall collisions, and reversing |
| `TrackZoneTest` | 4 | Turbo activation and expiry, pad direction, tire impacts, and loss of grip |
