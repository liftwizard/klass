```ansi
════════════════════════════════════════ [35mERR_TBL_TMP[m ════════════════════════════════════════
[31mError: Table 'NOT_TEMPORAL' is systemTemporal but class 'NotTemporal' is not.[m

At (StorageErrorTest.klass:233:20)

[39m  1║ [35mpackage [39mexample
[39m228║ [35mclass [39mNotTemporal
[39m229║ [36m{
[39m231║ [36m}
[39m233║ [35mtable [39mNOT_TEMPORAL [32msystemTemporal [32msystemTemporal
[39m   ║ [31m                   ^^^^^^^^^^^^^^ ^^^^^^^^^^^^^^
[39m234║ [36m{
[39m235║ [36m}
[m
[36mLocation:  [mStorageErrorTest.klass:233:20[m
[36mFile:      [mStorageErrorTest.klass[m
[36mLine:      [m233[m
[36mCharacter: [m20
═════════════════════════════════════════════════════════════════════════════════════════════
```
