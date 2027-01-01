```ansi
════════════════════════════════════════ [35mERR_REF_CMP[m ════════════════════════════════════════
[31mError: Association end 'Note.replyTo' can only be compared with null, using one of ['==', '!='].[m

At (StorageErrorTest.klass:226:18)

[39m  1║ [35mpackage [39mexample
[39m199║ [35massociation [39mNoteHasReplies
[39m200║ [36m{
[39m201║     [39mreplyTo[36m: [39mNote[36m[[34m0[36m..[34m1[36m][36m;
[39m202║     [39mreplies[36m: [39mNote[36m[[34m0[36m..[34m*[36m][36m;
[39m203║ [36m}
[39m221║ [35massociation [39mReferenceComparedWithLiteral
[39m222║ [36m{
[39m223║     [39mliteralOwner[36m: [39mJoinSource[36m[[34m0[36m..[34m1[36m][36m;
[39m224║     [39mliteralNotes[36m: [39mNote[36m[[34m0[36m..[34m*[36m][36m;
[39m226║     [35mrelationship [39mNote[36m.[39mreplyTo [35m== [34m1
[39m   ║ [31m                 ^^^^^^^^^^^^^^^^^
[39m227║ [36m}
[m
[36mLocation:  [mStorageErrorTest.klass:226:18[m
[36mFile:      [mStorageErrorTest.klass[m
[36mLine:      [m226[m
[36mCharacter: [m18
═════════════════════════════════════════════════════════════════════════════════════════════
```
