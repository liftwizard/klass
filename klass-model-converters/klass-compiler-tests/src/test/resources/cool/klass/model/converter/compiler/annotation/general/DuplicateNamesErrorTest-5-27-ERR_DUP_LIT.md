```ansi
════════════════════════════════════════ [35mERR_DUP_LIT[m ════════════════════════════════════════
[31mError: Duplicate enumeration pretty name: 'Duplicate pretty name'.[m

At (DuplicateNamesErrorTest.klass:5:28)

[39m1║ [35mpackage [39mdummy
[39m3║ [35menumeration [39mDuplicateTopLevelElement
[39m4║ [36m{
[39m5║     [39mDUPLICATE_ENUM_LITERAL[36m([34m"Duplicate pretty name"[36m)[36m,
[39m ║ [31m                           ^^^^^^^^^^^^^^^^^^^^^^^
[39m6║     [39mDUPLICATE_ENUM_LITERAL[36m([34m"Duplicate pretty name"[36m)[36m,
[39m ║ [31m                           ^^^^^^^^^^^^^^^^^^^^^^^
[39m7║ [36m}
[m
[36mLocation:  [mDuplicateNamesErrorTest.klass:5:28[m
[36mFile:      [mDuplicateNamesErrorTest.klass[m
[36mLine:      [m5[m
[36mCharacter: [m28
═════════════════════════════════════════════════════════════════════════════════════════════
```
