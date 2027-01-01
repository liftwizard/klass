```ansi
════════════════════════════════════════ [35mERR_FOR_REQ[m ════════════════════════════════════════
[31mError: Foreign key 'ThreeRequiredSiblingsSource.targetId' cannot be shared by required association ends 'ThreeRequiredSiblingsSource.firstSubTarget', 'ThreeRequiredSiblingsSource.secondSubTarget' and 'ThreeRequiredSiblingsSource.thirdSubTarget'. Each value matches the inherited key 'SuperTarget.id' of a single object, which cannot belong to classes 'FirstSubTarget', 'SecondSubTarget' and 'ThirdSubTarget' at the same time.[m

At (ForeignKeyMatchingDifferentKeysErrorTest.klass:361:50)

[39m  1║ [35mpackage [39mdummy
[39m 35║ [35mclass [39mSuperTarget
[39m   ║ [31m      [38;5;8m-----------
[39m 36║     [35mabstract
[39m 37║ [36m{
[39m 38║     [39mid    [36m: [35mLong [32mkey[36m;
[39m   ║ [31m    [38;5;8m--           [31m^^^
[39m 40║ [36m}
[39m 42║ [35mclass [39mFirstSubTarget
[39m   ║ [31m      [38;5;8m--------------
[39m 43║     [35mextends [39mSuperTarget
[39m   ║ [31m            [38;5;8m-----------
[39m 44║ [36m{
[39m 45║ [36m}
[39m 47║ [35mclass [39mSecondSubTarget
[39m   ║ [31m      [38;5;8m---------------
[39m 48║     [35mextends [39mSuperTarget
[39m   ║ [31m            [38;5;8m-----------
[39m 49║ [36m{
[39m 50║ [36m}
[39m 52║ [35mclass [39mThirdSubTarget
[39m   ║ [31m      [38;5;8m--------------
[39m 53║     [35mextends [39mSuperTarget
[39m   ║ [31m            [38;5;8m-----------
[39m 54║ [36m{
[39m 55║ [36m}
[39m350║ [35mclass [39mThreeRequiredSiblingsSource
[39m   ║ [31m      [38;5;8m---------------------------
[39m351║ [36m{
[39m353║     [39mtargetId[36m: [35mLong [32mprivate[36m;
[39m   ║ [31m    [38;5;8m--------
[39m354║ [36m}
[39m356║ [35massociation [39mThreeRequiredSiblingsSourceHasFirstSubTarget
[39m357║ [36m{
[39m358║     [39mthreeRequiredSiblingsSourcesOfFirstSubTarget[36m: [39mThreeRequiredSiblingsSource[36m[[34m0[36m..[34m*[36m][36m;
[39m   ║ [31m                                                  [38;5;8m---------------------------
[39m359║     [39mfirstSubTarget                              [36m: [39mFirstSubTarget[36m[[34m1[36m..[34m1[36m][36m;
[39m   ║ [31m                                                  [38;5;8m--------------
[39m361║     [35mrelationship [32mthis[36m.[39mtargetId [35m== [39mFirstSubTarget[36m.[39mid
[39m   ║ [31m                      [38;5;8m--------                   [31m^^
[39m362║ [36m}
[39m364║ [35massociation [39mThreeRequiredSiblingsSourceHasSecondSubTarget
[39m365║ [36m{
[39m366║     [39mthreeRequiredSiblingsSourcesOfSecondSubTarget[36m: [39mThreeRequiredSiblingsSource[36m[[34m0[36m..[34m*[36m][36m;
[39m   ║ [31m                                                   [38;5;8m---------------------------
[39m367║     [39msecondSubTarget                              [36m: [39mSecondSubTarget[36m[[34m1[36m..[34m1[36m][36m;
[39m   ║ [31m                                                   [38;5;8m---------------
[39m369║     [35mrelationship [32mthis[36m.[39mtargetId [35m== [39mSecondSubTarget[36m.[39mid
[39m   ║ [31m                      [38;5;8m--------                    [31m^^
[39m370║ [36m}
[39m372║ [35massociation [39mThreeRequiredSiblingsSourceHasThirdSubTarget
[39m373║ [36m{
[39m374║     [39mthreeRequiredSiblingsSourcesOfThirdSubTarget[36m: [39mThreeRequiredSiblingsSource[36m[[34m0[36m..[34m*[36m][36m;
[39m   ║ [31m                                                  [38;5;8m---------------------------
[39m375║     [39mthirdSubTarget                              [36m: [39mThirdSubTarget[36m[[34m1[36m..[34m1[36m][36m;
[39m   ║ [31m                                                  [38;5;8m--------------
[39m377║     [35mrelationship [32mthis[36m.[39mtargetId [35m== [39mThirdSubTarget[36m.[39mid
[39m   ║ [31m                      [38;5;8m--------                   [31m^^
[39m378║ [36m}
[m
[36mLocation:  [mForeignKeyMatchingDifferentKeysErrorTest.klass:361:50[m
[36mFile:      [mForeignKeyMatchingDifferentKeysErrorTest.klass[m
[36mLine:      [m361[m
[36mCharacter: [m50
═════════════════════════════════════════════════════════════════════════════════════════════
```
