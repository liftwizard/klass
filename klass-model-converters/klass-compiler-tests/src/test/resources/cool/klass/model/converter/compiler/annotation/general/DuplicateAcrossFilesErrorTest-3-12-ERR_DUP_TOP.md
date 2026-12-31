```ansi
════════════════════════════════════════ [35mERR_DUP_TOP[m ════════════════════════════════════════
[31mError: Duplicate top level item name: 'DuplicateName'.[m

At (DuplicateAcrossFilesErrorTestOther.klass:3:13)

[39m1║ [35mpackage [39mdummy
[39m3║ [35menumeration [39mDuplicateName
[39m ║ [31m            ^^^^^^^^^^^^^
[39m4║ [36m{
[39m6║ [36m}
[m
And at (DuplicateAcrossFilesErrorTest.klass:3:7)

[39m1║ [35mpackage [39mdummy
[39m3║ [35mclass [39mDuplicateName
[39m ║ [31m      ^^^^^^^^^^^^^
[39m4║ [36m{
[39m6║ [36m}
[m
[36mLocation:  [mDuplicateAcrossFilesErrorTestOther.klass:3:13[m
[36mFile:      [mDuplicateAcrossFilesErrorTestOther.klass[m
[36mLine:      [m3[m
[36mCharacter: [m13
═════════════════════════════════════════════════════════════════════════════════════════════
```
