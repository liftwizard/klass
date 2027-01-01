```ansi
════════════════════════════════════════ [35mERR_MTM_OWN[m ════════════════════════════════════════
[31mError: Many-to-many association 'NeitherEndOwned' must have exactly one owned end but 'students' and 'courses' are both unowned.[m

At (ManyToManyAssociationErrorTest.klass:76:5)

[39m 1║ [35mpackage [39mdummy
[39m74║ [35massociation [39mNeitherEndOwned
[39m75║ [36m{
[39m76║     [39mstudents[36m: [39mStudent[36m[[34m0[36m..[34m*[36m][36m;
[39m  ║ [31m    ^^^^^^^^
[39m77║     [39mcourses [36m: [39mCourse[36m[[34m0[36m..[34m*[36m][36m;
[39m  ║ [31m    ^^^^^^^
[39m78║ [36m}
[m
[36mLocation:  [mManyToManyAssociationErrorTest.klass:76:5[m
[36mFile:      [mManyToManyAssociationErrorTest.klass[m
[36mLine:      [m76[m
[36mCharacter: [m5
═════════════════════════════════════════════════════════════════════════════════════════════
```
