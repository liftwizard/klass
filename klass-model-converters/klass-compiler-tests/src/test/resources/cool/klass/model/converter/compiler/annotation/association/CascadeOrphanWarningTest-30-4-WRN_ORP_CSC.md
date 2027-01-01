```ansi
════════════════════════════════════════ [35mWRN_ORP_CSC[m ════════════════════════════════════════
[33mWarning: Association end 'OwnedChild.orphanedRefs' is not owned. 'OrphanedRef' rows would be orphaned when 'OwnedChild' is deleted. Consider adding 'owned' to this end.[m

At (CascadeOrphanWarningTest.klass:30:5)

[39m 1║ [35mpackage [39mdummy
[39m 8║ [35mclass [39mOwnedChild
[39m  ║ [33m      [38;5;8m----------
[39m 9║ [36m{
[39m10║     [39mrootId[36m: [35mString [32mkey[36m;
[39m  ║ [33m    [38;5;8m------
[39m11║     [39mchildId[36m: [35mString [32mkey[36m;
[39m  ║ [33m    [38;5;8m-------
[39m12║ [36m}
[39m14║ [35mclass [39mOrphanedRef
[39m  ║ [33m      [38;5;8m-----------
[39m15║ [36m{
[39m17║     [39mchildRootId[36m: [35mString[36m;
[39m  ║ [33m    [38;5;8m-----------
[39m18║     [39mchildChildId[36m: [35mString[36m;
[39m  ║ [33m    [38;5;8m------------
[39m19║ [36m}
[39m27║ [35massociation [39mOrphanedRefReferencesOwnedChild
[39m28║ [36m{
[39m29║     [39mownedChild[36m: [39mOwnedChild[36m[[34m1[36m..[34m1[36m][36m;
[39m  ║ [33m                [38;5;8m----------
[39m30║     [39morphanedRefs[36m: [39mOrphanedRef[36m[[34m0[36m..[34m*[36m][36m;
[39m  ║ [33m    ^^^^^^^^^^^^  [38;5;8m-----------
[39m32║     [35mrelationship [32mthis[36m.[39mrootId [35m== [39mOrphanedRef[36m.[39mchildRootId
[39m  ║ [33m                      [38;5;8m------                -----------
[39m33║             [35m&& [32mthis[36m.[39mchildId [35m== [39mOrphanedRef[36m.[39mchildChildId
[39m  ║ [33m                    [38;5;8m-------                ------------
[39m34║ [36m}
[m
[36mLocation:  [mCascadeOrphanWarningTest.klass:30:5[m
[36mFile:      [mCascadeOrphanWarningTest.klass[m
[36mLine:      [m30[m
[36mCharacter: [m5
═════════════════════════════════════════════════════════════════════════════════════════════
```
