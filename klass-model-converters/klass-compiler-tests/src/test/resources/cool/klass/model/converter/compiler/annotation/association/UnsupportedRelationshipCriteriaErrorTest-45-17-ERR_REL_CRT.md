```ansi
════════════════════════════════════════ [35mERR_REL_CRT[m ════════════════════════════════════════
[31mError: Relationship in association 'SourceHasAllTargets' cannot use 'all'.[m

At (UnsupportedRelationshipCriteriaErrorTest.klass:45:18)

[39m 1║ [35mpackage [39mdummy
[39m40║ [35massociation [39mSourceHasAllTargets
[39m41║ [36m{
[39m42║     [39msource[36m: [39mSource[36m[[34m1[36m..[34m1[36m][36m;
[39m43║     [39mallTargets[36m: [39mAllTarget[36m[[34m0[36m..[34m*[36m][36m;
[39m45║     [35mrelationship [35mall
[39m  ║ [31m                 ^^^
[39m46║ [36m}
[m
[36mLocation:  [mUnsupportedRelationshipCriteriaErrorTest.klass:45:18[m
[36mFile:      [mUnsupportedRelationshipCriteriaErrorTest.klass[m
[36mLine:      [m45[m
[36mCharacter: [m18
═════════════════════════════════════════════════════════════════════════════════════════════
```
