```ansi
════════════════════════════════════════ [35mERR_FOR_INH[m ════════════════════════════════════════
[31mError: Association end 'InheritedInterfaceForeignKeySource.inheritedInterfaceForeignKeyTarget' has inherited foreign keys [ForeignKeyInterface.interfaceTargetId] that are not part of the key. Foreign keys that are not part of the key must be declared in the class of the association end, because inheriting them is not supported yet.[m

At (InheritedForeignKeyErrorTest.klass:120:23)

[39m  1║ [35mpackage [39mdummy
[39m 51║ [35minterface [39mForeignKeyInterface
[39m   ║ [31m          [38;5;8m-------------------
[39m 52║ [36m{
[39m 53║     [39minterfaceTargetId[36m: [35mLong [32mprivate[36m;
[39m   ║ [31m    [38;5;8m-----------------
[39m 54║ [36m}
[39m103║ [35mclass [39mSuperImplementedSource
[39m   ║ [31m      [38;5;8m----------------------
[39m104║     [35mabstract
[39m105║     [35mimplements [39mForeignKeyInterface
[39m   ║ [31m               [38;5;8m-------------------
[39m106║ [36m{
[39m108║ [36m}
[39m110║ [35mclass [39mInheritedInterfaceForeignKeySource
[39m   ║ [31m      [38;5;8m----------------------------------
[39m111║     [35mextends [39mSuperImplementedSource
[39m   ║ [31m            [38;5;8m----------------------
[39m112║ [36m{
[39m113║ [36m}
[39m115║ [35massociation [39mInheritedInterfaceForeignKeySourceHasTarget
[39m116║ [36m{
[39m117║     [39minheritedInterfaceForeignKeySources[36m: [39mInheritedInterfaceForeignKeySource[36m[[34m0[36m..[34m*[36m][36m;
[39m   ║ [31m                                         [38;5;8m----------------------------------
[39m118║     [39minheritedInterfaceForeignKeyTarget [36m: [39mTarget[36m[[34m1[36m..[34m1[36m][36m;
[39m120║     [35mrelationship [32mthis[36m.[39minterfaceTargetId [35m== [39mTarget[36m.[39mid
[39m   ║ [31m                      ^^^^^^^^^^^^^^^^^
[39m121║ [36m}
[m
[36mLocation:  [mInheritedForeignKeyErrorTest.klass:120:23[m
[36mFile:      [mInheritedForeignKeyErrorTest.klass[m
[36mLine:      [m120[m
[36mCharacter: [m23
═════════════════════════════════════════════════════════════════════════════════════════════
```
