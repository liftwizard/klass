```ansi
════════════════════════════════════════ [35mERR_OWN_KEY[m ════════════════════════════════════════
[31mError: Association end 'CompoundSharedKeySource.target' must be owned, because 'CompoundSharedKeyTarget' cannot exist without its 'CompoundSharedKeySource'. Its whole key [CompoundSharedKeyTarget.sourceFirstId, CompoundSharedKeyTarget.sourceSecondId] is a foreign key to [CompoundSharedKeySource.firstId, CompoundSharedKeySource.secondId].[m

At (UnownedSharedKeyErrorTest.klass:96:5)

[39m  1║ [35mpackage [39mdummy
[39m 80║ [35mclass [39mCompoundSharedKeySource
[39m   ║ [31m      [38;5;8m-----------------------
[39m 81║ [36m{
[39m 82║     [39mfirstId[36m: [35mLong [32mkey[36m;
[39m   ║ [31m    [38;5;8m-------       ---
[39m 83║     [39msecondId[36m: [35mLong [32mkey[36m;
[39m   ║ [31m    [38;5;8m--------       ---
[39m 84║ [36m}
[39m 86║ [35mclass [39mCompoundSharedKeyTarget
[39m   ║ [31m      [38;5;8m-----------------------
[39m 87║ [36m{
[39m 88║     [39msourceFirstId[36m: [35mLong [32mkey [32mprivate[36m;
[39m   ║ [31m    [38;5;8m-------------       ---
[39m 89║     [39msourceSecondId[36m: [35mLong [32mkey [32mprivate[36m;
[39m   ║ [31m    [38;5;8m--------------       ---
[39m 91║ [36m}
[39m 93║ [35massociation [39mCompoundSharedKey
[39m 94║ [36m{
[39m 95║     [39msource[36m: [39mCompoundSharedKeySource[36m[[34m1[36m..[34m1[36m][36m;
[39m   ║ [31m            [38;5;8m-----------------------
[39m 96║     [39mtarget[36m: [39mCompoundSharedKeyTarget[36m[[34m0[36m..[34m1[36m][36m;
[39m   ║ [31m    ^^^^^^  [38;5;8m-----------------------
[39m 98║     [35mrelationship [32mthis[36m.[39mfirstId [35m== [39mCompoundSharedKeyTarget[36m.[39msourceFirstId
[39m   ║ [31m                      [38;5;8m-------    ----------------------- -------------
[39m 99║             [35m&& [32mthis[36m.[39msecondId [35m== [39mCompoundSharedKeyTarget[36m.[39msourceSecondId
[39m   ║ [31m                    [38;5;8m--------    ----------------------- --------------
[39m100║ [36m}
[m
[36mLocation:  [mUnownedSharedKeyErrorTest.klass:96:5[m
[36mFile:      [mUnownedSharedKeyErrorTest.klass[m
[36mLine:      [m96[m
[36mCharacter: [m5
═════════════════════════════════════════════════════════════════════════════════════════════
```
