```ansi
════════════════════════════════════════ [35mWRN_ORP_CSC[m ════════════════════════════════════════
[33mWarning: Association end 'Parent.children' is not owned. 'Child' rows would be orphaned when 'Parent' is deleted. Consider adding 'owned' to this end.[m

At (CascadeOrphanWarningTest.klass:50:2)

[39m 1║ [35mpackage [39mdummy
[39m47║ [35massociation [39mParentHasChildren
[39m48║ [36m{
[39m49║ 	[39mparent[36m: [39mParent[36m[[34m1[36m..[34m1[36m][36m;
[39m50║ 	[39mchildren[36m: [39mChild[36m[[34m0[36m..[34m*[36m][36m;
[39m  ║ [33m	^^^^^^^^
[39m51║ [36m}
[m
[36mLocation:  [mCascadeOrphanWarningTest.klass:50:2[m
[36mFile:      [mCascadeOrphanWarningTest.klass[m
[36mLine:      [m50[m
[36mCharacter: [m2
═════════════════════════════════════════════════════════════════════════════════════════════
```
