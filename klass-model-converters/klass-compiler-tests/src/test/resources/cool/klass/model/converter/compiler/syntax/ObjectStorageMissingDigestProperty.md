```ansi
════════════════════════════════════════ [35mERR_SYNTAX[m ════════════════════════════════════════
[31mError: objectStorage needs its digest property and algorithm in parentheses, for example objectStorage(this.digest, "algorithm").[m

At (ObjectStorageMissingDigestProperty.klass:6:21)

[39m1║ [35mpackage [39mtest
[39m3║ [35mclass [39mExample
[39m4║ [36m{
[39m6║     [39mcontent[36m: [35mString [32mobjectStorage[36m([34m"sha256"[36m)[36m;
[39m ║ [31m                    ^^^^^^^^^^^^^
[39m7║ [36m}
[m
[36mLocation:  [mObjectStorageMissingDigestProperty.klass:6:21[m
[36mFile:      [mObjectStorageMissingDigestProperty.klass[m
[36mLine:      [m6[m
[36mCharacter: [m21
═════════════════════════════════════════════════════════════════════════════════════════════
```
