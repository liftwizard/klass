```ansi
════════════════════════════════════════ [35mERR_FOR_INH[m ════════════════════════════════════════
[31mError: Association end 'InheritedForeignKeyNode.parent' has inherited foreign keys [SuperNode.parentId] that are not part of the key. Foreign keys that are not part of the key must be declared in the class of the association end, because inheriting them is not supported yet.[m

At (InheritedForeignKeyErrorTest.klass:100:53)

[39m  1║ [35mpackage [39mdummy
[39m 83║ [35mclass [39mSuperNode
[39m   ║ [31m      [38;5;8m---------
[39m 84║     [35mabstract
[39m 85║ [36m{
[39m 87║     [39mparentId[36m: [35mLong[36m? [32mprivate[36m;
[39m   ║ [31m    [38;5;8m--------
[39m 88║ [36m}
[39m 90║ [35mclass [39mInheritedForeignKeyNode
[39m   ║ [31m      [38;5;8m-----------------------
[39m 91║     [35mextends [39mSuperNode
[39m   ║ [31m            [38;5;8m---------
[39m 92║ [36m{
[39m 93║ [36m}
[39m 95║ [35massociation [39mInheritedForeignKeyNodeHasChildren
[39m 96║ [36m{
[39m 97║     [39mparent  [36m: [39mInheritedForeignKeyNode[36m[[34m0[36m..[34m1[36m][36m;
[39m 98║     [39mchildren[36m: [39mInheritedForeignKeyNode[36m[[34m0[36m..[34m*[36m][36m;
[39m   ║ [31m              [38;5;8m-----------------------
[39m100║     [35mrelationship [32mthis[36m.[39mid [35m== [39mInheritedForeignKeyNode[36m.[39mparentId
[39m   ║ [31m                            [38;5;8m----------------------- [31m^^^^^^^^
[39m101║ [36m}
[m
[36mLocation:  [mInheritedForeignKeyErrorTest.klass:100:53[m
[36mFile:      [mInheritedForeignKeyErrorTest.klass[m
[36mLine:      [m100[m
[36mCharacter: [m53
═════════════════════════════════════════════════════════════════════════════════════════════
```
