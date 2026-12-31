```ansi
════════════════════════════════════════ [35mERR_REL_CRT[m ════════════════════════════════════════
[31mError: Relationship in association 'SourceHasOrTargets' compares 'this.key' with 'OrTarget.otherSourceKey' inside '||', which can only combine filters that compare a property with a literal or null.[m

At (UnsupportedRelationshipCriteriaErrorTest.klass:37:52)

[39m 1║ [35mpackage [39mdummy
[39m32║ [35massociation [39mSourceHasOrTargets
[39m33║ [36m{
[39m34║     [39msource[36m: [39mSource[36m[[34m0[36m..[34m1[36m][36m;
[39m35║     [39morTargets[36m: [39mOrTarget[36m[[34m0[36m..[34m*[36m][36m;
[39m37║     [35mrelationship [32mthis[36m.[39mkey [35m== [39mOrTarget[36m.[39msourceKey [35m|| [32mthis[36m.[39mkey [35m== [39mOrTarget[36m.[39motherSourceKey
[39m  ║ [31m                                                   ^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^
[39m38║ [36m}
[m
[36mLocation:  [mUnsupportedRelationshipCriteriaErrorTest.klass:37:52[m
[36mFile:      [mUnsupportedRelationshipCriteriaErrorTest.klass[m
[36mLine:      [m37[m
[36mCharacter: [m52
═════════════════════════════════════════════════════════════════════════════════════════════
```
