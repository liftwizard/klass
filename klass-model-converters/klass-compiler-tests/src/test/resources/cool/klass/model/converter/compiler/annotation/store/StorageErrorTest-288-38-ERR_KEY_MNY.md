```ansi
════════════════════════════════════════ [35mERR_KEY_MNY[m ════════════════════════════════════════
[31mError: Association end 'ReusedColumnParent.onlyReferences' is to-many, but the whole key of 'OnlyReferenceIsKey' is the reference 'onlyReferenceParent'.[m

At (StorageErrorTest.klass:288:39)

[39m  1║ [35mpackage [39mexample
[39m280║ [35mclass [39mOnlyReferenceIsKey
[39m281║ [36m{
[39m283║ [36m}
[39m285║ [35massociation [39mParentHasManyWithoutKey
[39m286║ [36m{
[39m287║     [39monlyReferenceParent[36m: [39mReusedColumnParent[36m[[34m1[36m..[34m1[36m][36m;
[39m288║     [39monlyReferences[36m: [39mOnlyReferenceIsKey[36m[[34m0[36m..[34m*[36m][36m;
[39m   ║ [31m                                      ^^^^^^
[39m289║ [36m}
[m
[36mLocation:  [mStorageErrorTest.klass:288:39[m
[36mFile:      [mStorageErrorTest.klass[m
[36mLine:      [m288[m
[36mCharacter: [m39
═════════════════════════════════════════════════════════════════════════════════════════════
```
