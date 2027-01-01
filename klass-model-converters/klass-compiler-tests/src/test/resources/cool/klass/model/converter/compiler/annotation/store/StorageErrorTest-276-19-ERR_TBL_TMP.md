```ansi
════════════════════════════════════════ [35mERR_TBL_TMP[m ════════════════════════════════════════
[31mError: Table 'NOT_TEMPORAL' is systemTemporal but class 'NotTemporal' is not.[m

At (StorageErrorTest.klass:276:20)

[39m  1║ [35mpackage [39mexample
[39m271║ [35mclass [39mNotTemporal
[39m272║ [36m{
[39m274║ [36m}
[39m276║ [35mtable [39mNOT_TEMPORAL [32msystemTemporal [32msystemTemporal
[39m   ║ [31m                   ^^^^^^^^^^^^^^ ^^^^^^^^^^^^^^
[39m277║ [36m{
[39m278║ [36m}
[m
[36mLocation:  [mStorageErrorTest.klass:276:20[m
[36mFile:      [mStorageErrorTest.klass[m
[36mLine:      [m276[m
[36mCharacter: [m20
═════════════════════════════════════════════════════════════════════════════════════════════
```
