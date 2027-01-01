```ansi
════════════════════════════════════════ [35mERR_MAP_OPT[m ════════════════════════════════════════
[31mError: Association end 'Child.parent' is required but is held by optional columns [CHILD.OPTIONAL_PARENT_KEY].[m

At (StorageErrorTest.klass:17:19)

[39m 1║ [35mpackage [39mexample
[39m15║ [35massociation [39mParentHasChildren
[39m16║ [36m{
[39m17║     [39mparent[36m: [39mParent[36m[[34m1[36m..[34m1[36m][36m;
[39m  ║ [31m                  ^^^^^^
[39m18║     [39mchildren[36m: [39mChild[36m[[34m0[36m..[34m*[36m][36m;
[39m19║ [36m}
[39m60║ [35mtable [39mCHILD
[39m61║ [36m{
[39m64║     [39mOPTIONAL_PARENT_KEY[36m: [35mString[36m?[36m;
[39m  ║ [31m    [38;5;8m-------------------        [31m^
[39m65║ [36m}
[39m76║ [35mmap [35massociation [39mParentHasChildren
[39m77║ [36m{
[39m78║     [35mjoin [39mPARENT[36m.[39mKEY [35m== [39mCHILD[36m.[39mOPTIONAL_PARENT_KEY[36m;
[39m  ║ [31m                             [38;5;8m-------------------
[39m79║ [36m}
[m
[36mLocation:  [mStorageErrorTest.klass:17:19[m
[36mFile:      [mStorageErrorTest.klass[m
[36mLine:      [m17[m
[36mCharacter: [m19
═════════════════════════════════════════════════════════════════════════════════════════════
```
