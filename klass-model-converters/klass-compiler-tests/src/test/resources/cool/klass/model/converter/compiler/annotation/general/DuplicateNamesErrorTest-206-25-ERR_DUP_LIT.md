```ansi
════════════════════════════════════════ [35mERR_DUP_LIT[m ════════════════════════════════════════
[31mError: Enumeration pretty name 'CLASHING_NAME' is also the name of another literal.[m

At (DuplicateNamesErrorTest.klass:206:26)

[39m  1║ [35mpackage [39mdummy
[39m204║ [35menumeration [39mPrettyNameClashesWithName
[39m205║ [36m{
[39m206║     [39mCLASHING_PRETTY_NAME[36m([34m"CLASHING_NAME"[36m)[36m,
[39m   ║ [31m                         ^^^^^^^^^^^^^^^
[39m207║     [39mCLASHING_NAME[36m,
[39m   ║ [31m    ^^^^^^^^^^^^^
[39m209║ [36m}
[m
[36mLocation:  [mDuplicateNamesErrorTest.klass:206:26[m
[36mFile:      [mDuplicateNamesErrorTest.klass[m
[36mLine:      [m206[m
[36mCharacter: [m26
═════════════════════════════════════════════════════════════════════════════════════════════
```
