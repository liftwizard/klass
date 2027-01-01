```ansi
════════════════════════════════════════ [35mERR_MAP_TYP[m ════════════════════════════════════════
[31mError: Column 'REUSED_COLUMN_CHILD.PARENT_ID' has type 'String' but holds association end 'ReusedColumnChild.parent', whose key 'REUSED_COLUMN_PARENT.ID' has type 'Long'.[m

At (StorageErrorTest.klass:245:15)

[39m  1║ [35mpackage [39mexample
[39m237║ [35mclass [39mReusedColumnParent
[39m238║ [36m{
[39m239║     [39mid[36m: [35mLong [32mkey[36m;
[39m   ║ [31m        ^^^^
[39m240║ [36m}
[39m242║ [35mclass [39mReusedColumnChild
[39m   ║ [31m      [38;5;8m-----------------
[39m243║ [36m{
[39m245║     [39mparentId[36m: [35mString[36m;
[39m   ║ [31m              ^^^^^^
[39m246║ [36m}
[39m248║ [35massociation [39mReusedColumn
[39m249║ [36m{
[39m250║     [39mparent[36m: [39mReusedColumnParent[36m[[34m0[36m..[34m1[36m][36m;
[39m251║     [39mreusedColumnChildren[36m: [39mReusedColumnChild[36m[[34m0[36m..[34m*[36m][36m;
[39m   ║ [31m                          [38;5;8m-----------------
[39m252║ [36m}
[m
[36mLocation:  [mStorageErrorTest.klass:245:15[m
[36mFile:      [mStorageErrorTest.klass[m
[36mLine:      [m245[m
[36mCharacter: [m15
═════════════════════════════════════════════════════════════════════════════════════════════
```
