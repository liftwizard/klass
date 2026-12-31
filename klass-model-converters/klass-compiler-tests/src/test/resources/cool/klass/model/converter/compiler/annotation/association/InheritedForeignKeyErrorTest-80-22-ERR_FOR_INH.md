```ansi
════════════════════════════════════════ [35mERR_FOR_INH[m ════════════════════════════════════════
[31mError: Association end 'InheritedForeignKeySource.inheritedForeignKeyTarget' has inherited foreign keys [SuperSource.inheritedTargetId] that are not part of the key. Foreign keys that are not part of the key must be declared in the class of the association end, because inheriting them is not supported yet.[m

At (InheritedForeignKeyErrorTest.klass:80:23)

[39m 1║ [35mpackage [39mdummy
[39m 8║ [35mclass [39mSuperSource
[39m  ║ [31m      [38;5;8m-----------
[39m 9║     [35mabstract
[39m10║ [36m{
[39m13║     [39minheritedTargetId   [36m: [35mLong [32mprivate[36m;
[39m  ║ [31m    [38;5;8m-----------------
[39m14║ [36m}
[39m70║ [35mclass [39mInheritedForeignKeySource
[39m  ║ [31m      [38;5;8m-------------------------
[39m71║     [35mextends [39mSuperSource
[39m  ║ [31m            [38;5;8m-----------
[39m72║ [36m{
[39m73║ [36m}
[39m75║ [35massociation [39mInheritedForeignKeySourceHasTarget
[39m76║ [36m{
[39m77║     [39minheritedForeignKeySources[36m: [39mInheritedForeignKeySource[36m[[34m0[36m..[34m*[36m][36m;
[39m  ║ [31m                                [38;5;8m-------------------------
[39m78║     [39minheritedForeignKeyTarget [36m: [39mTarget[36m[[34m1[36m..[34m1[36m][36m;
[39m80║     [35mrelationship [32mthis[36m.[39minheritedTargetId [35m== [39mTarget[36m.[39mid
[39m  ║ [31m                      ^^^^^^^^^^^^^^^^^
[39m81║ [36m}
[m
[36mLocation:  [mInheritedForeignKeyErrorTest.klass:80:23[m
[36mFile:      [mInheritedForeignKeyErrorTest.klass[m
[36mLine:      [m80[m
[36mCharacter: [m23
═════════════════════════════════════════════════════════════════════════════════════════════
```
