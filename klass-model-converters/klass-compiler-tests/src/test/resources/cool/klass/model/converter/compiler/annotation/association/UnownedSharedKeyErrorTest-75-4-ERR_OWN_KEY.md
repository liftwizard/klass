```ansi
════════════════════════════════════════ [35mERR_OWN_KEY[m ════════════════════════════════════════
[31mError: Association end 'SharedKeySource.target' must be owned, because 'SharedKeyTarget' cannot exist without its 'SharedKeySource'. Its whole key [SharedKeyTarget.sharedKeySourceId] is a foreign key to [SharedKeySource.sharedKeySourceId].[m

At (UnownedSharedKeyErrorTest.klass:75:5)

[39m 1║ [35mpackage [39mdummy
[39m61║ [35mclass [39mSharedKeySource
[39m  ║ [31m      [38;5;8m---------------
[39m62║ [36m{
[39m63║     [39msharedKeySourceId[36m: [35mLong [32mkey[36m;
[39m  ║ [31m    [38;5;8m-----------------       ---
[39m64║ [36m}
[39m66║ [35mclass [39mSharedKeyTarget
[39m  ║ [31m      [38;5;8m---------------
[39m67║ [36m{
[39m68║     [39msharedKeySourceId[36m: [35mLong [32mkey [32mprivate[36m;
[39m  ║ [31m    [38;5;8m-----------------       ---
[39m70║ [36m}
[39m72║ [35massociation [39mSharedKey
[39m73║ [36m{
[39m74║     [39msource[36m: [39mSharedKeySource[36m[[34m1[36m..[34m1[36m][36m;
[39m  ║ [31m            [38;5;8m---------------
[39m75║     [39mtarget[36m: [39mSharedKeyTarget[36m[[34m0[36m..[34m1[36m][36m;
[39m  ║ [31m    ^^^^^^  [38;5;8m---------------
[39m77║     [35mrelationship [32mthis[36m.[39msharedKeySourceId [35m== [39mSharedKeyTarget[36m.[39msharedKeySourceId
[39m  ║ [31m                      [38;5;8m-----------------    --------------- -----------------
[39m78║ [36m}
[m
[36mLocation:  [mUnownedSharedKeyErrorTest.klass:75:5[m
[36mFile:      [mUnownedSharedKeyErrorTest.klass[m
[36mLine:      [m75[m
[36mCharacter: [m5
═════════════════════════════════════════════════════════════════════════════════════════════
```
