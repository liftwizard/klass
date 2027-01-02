```ansi
════════════════════════════════════════ [35mERR_OVR_AMB[m ════════════════════════════════════════
[31mError: Class 'SubClass' inherits properties [InterfaceOfSuperSuperClass.redeclaredKey, InterfaceOfSubClass.redeclaredKey] from unrelated interfaces. Expected 'SubClass' to declare [redeclaredKey].[m

At (CriteriaTypeMismatchErrorTest.klass:51:13)

[39m 1║ [35mpackage [39mdummy
[39m22║ [35minterface [39mInterfaceOfSuperSuperClass
[39m  ║ [31m          [38;5;8m--------------------------
[39m23║ [36m{
[39m24║     [39mredeclaredKey[36m: [35mString[36m?[36m;
[39m  ║ [31m    ^^^^^^^^^^^^^
[39m25║ [36m}
[39m31║ [35minterface [39mInterfaceOfSubClass
[39m  ║ [31m          [38;5;8m-------------------
[39m32║ [36m{
[39m33║     [39mredeclaredKey[36m: [35mLong[36m?[36m;
[39m  ║ [31m    ^^^^^^^^^^^^^
[39m34║ [36m}
[39m36║ [35mclass [39mSuperSuperClass
[39m  ║ [31m      [38;5;8m---------------
[39m37║     [35mabstract
[39m38║     [35mimplements [39mInterfaceOfSuperSuperClass
[39m  ║ [31m               [38;5;8m--------------------------
[39m39║ [36m{
[39m41║ [36m}
[39m43║ [35mclass [39mSuperClass
[39m  ║ [31m      [38;5;8m----------
[39m44║     [35mabstract
[39m45║     [35mextends [39mSuperSuperClass
[39m  ║ [31m            [38;5;8m---------------
[39m46║     [35mimplements [39mInterfaceOfSuperClass
[39m47║ [36m{
[39m48║ [36m}
[39m50║ [35mclass [39mSubClass
[39m51║     [35mextends [39mSuperClass
[39m  ║ [31m            [38;5;8m----------
[39m52║     [35mimplements [39mInterfaceOfSubClass
[39m  ║ [31m               [38;5;8m-------------------
[39m53║ [36m{
[39m54║ [36m}
[m
[36mLocation:  [mCriteriaTypeMismatchErrorTest.klass:51:13[m
[36mFile:      [mCriteriaTypeMismatchErrorTest.klass[m
[36mLine:      [m51[m
[36mCharacter: [m13
═════════════════════════════════════════════════════════════════════════════════════════════
```
