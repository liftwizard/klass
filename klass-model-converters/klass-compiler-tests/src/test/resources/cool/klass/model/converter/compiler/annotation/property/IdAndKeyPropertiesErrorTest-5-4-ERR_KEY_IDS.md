```ansi
════════════════════════════════════════ [35mERR_KEY_IDS[m ════════════════════════════════════════
[31mError: Class 'ExampleClass' may have id properties or non-id key properties, but not both. Id properties: [ExampleClass.id]. Non-id key properties: [ExampleClass.key].[m

At (IdAndKeyPropertiesErrorTest.klass:5:5)

[39m1║ [35mpackage [39mexample
[39m3║ [35mclass [39mExampleClass
[39m4║ [36m{
[39m5║     [39mkey[36m: [35mLong [32mkey[36m;
[39m ║ [31m    ^^^
[39m6║     [39mid[36m: [35mLong [32mid[36m;
[39m ║ [31m    ^^
[39m7║ [36m}
[m
[36mLocation:  [mIdAndKeyPropertiesErrorTest.klass:5:5[m
[36mFile:      [mIdAndKeyPropertiesErrorTest.klass[m
[36mLine:      [m5[m
[36mCharacter: [m5
═════════════════════════════════════════════════════════════════════════════════════════════
```
