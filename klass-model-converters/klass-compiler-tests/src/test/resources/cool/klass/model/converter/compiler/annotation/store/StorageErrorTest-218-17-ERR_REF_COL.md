```ansi
════════════════════════════════════════ [35mERR_REF_COL[m ════════════════════════════════════════
[31mError: Association end 'Note.replies' can't be compared with null because the reference is held by 'Note.replyTo'.[m

At (StorageErrorTest.klass:218:18)

[39m  1║ [35mpackage [39mexample
[39m199║ [35massociation [39mNoteHasReplies
[39m200║ [36m{
[39m201║     [39mreplyTo[36m: [39mNote[36m[[34m0[36m..[34m1[36m][36m;
[39m   ║ [31m             [38;5;8m----
[39m202║     [39mreplies[36m: [39mNote[36m[[34m0[36m..[34m*[36m][36m;
[39m   ║ [31m             [38;5;8m----
[39m203║ [36m}
[39m213║ [35massociation [39mReferenceHeldByOtherEnd
[39m214║ [36m{
[39m215║     [39motherEndOwner[36m: [39mJoinSource[36m[[34m0[36m..[34m1[36m][36m;
[39m216║     [39motherEndNotes[36m: [39mNote[36m[[34m0[36m..[34m*[36m][36m;
[39m218║     [35mrelationship [39mNote[36m.[39mreplies [35m== [35mnull
[39m   ║ [31m                 ^^^^^^^^^^^^
[39m219║ [36m}
[m
[36mLocation:  [mStorageErrorTest.klass:218:18[m
[36mFile:      [mStorageErrorTest.klass[m
[36mLine:      [m218[m
[36mCharacter: [m18
═════════════════════════════════════════════════════════════════════════════════════════════
```
