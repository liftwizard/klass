```ansi
════════════════════════════════════════ [35mERR_MAP_TYP[m ════════════════════════════════════════
[31mError: Column 'REUSED_COLUMN_CHILD.PARENT_ID' has type 'String' but holds association end 'ReusedColumnChild.parent', whose key 'REUSED_COLUMN_PARENT.ID' has type 'Long'.[m

At (StorageErrorTest.klass:202:15)

[39m  1║ [35mpackage [39mexample
[39m194║ [35mclass [39mReusedColumnParent
[39m195║ [36m{
[39m196║     [39mid[36m: [35mLong [32mkey[36m;
[39m   ║ [31m        ^^^^
[39m197║ [36m}
[39m199║ [35mclass [39mReusedColumnChild
[39m   ║ [31m      [38;5;8m-----------------
[39m200║ [36m{
[39m202║     [39mparentId[36m: [35mString[36m;
[39m   ║ [31m              ^^^^^^
[39m203║ [36m}
[39m205║ [35massociation [39mReusedColumn
[39m206║ [36m{
[39m207║     [39mparent[36m: [39mReusedColumnParent[36m[[34m0[36m..[34m1[36m][36m;
[39m208║     [39mreusedColumnChildren[36m: [39mReusedColumnChild[36m[[34m0[36m..[34m*[36m][36m;
[39m   ║ [31m                          [38;5;8m-----------------
[39m209║ [36m}
[m
[36mLocation:  [mStorageErrorTest.klass:202:15[m
[36mFile:      [mStorageErrorTest.klass[m
[36mLine:      [m202[m
[36mCharacter: [m15
═════════════════════════════════════════════════════════════════════════════════════════════
```
