```ansi
════════════════════════════════════════ [35mERR_REF_FLT[m ════════════════════════════════════════
[31mError: Association end 'Note.referenceIsNullOwner' has a filtered relationship, so it can't be compared with null.[m

At (StorageErrorTest.klass:234:18)

[39m  1║ [35mpackage [39mexample
[39m205║ [35massociation [39mReferenceIsNullOK
[39m206║ [36m{
[39m207║     [39mreferenceIsNullOwner[36m: [39mJoinSource[36m[[34m0[36m..[34m1[36m][36m;
[39m208║     [39mreferenceIsNullNotes[36m: [39mNote[36m[[34m0[36m..[34m*[36m][36m;
[39m210║     [35mrelationship [39mNote[36m.[39mreplyTo [35m== [35mnull
[39m   ║ [31m                 ^^^^^^^^^^^^^^^^^^^^
[39m211║ [36m}
[39m229║ [35massociation [39mFilteredReferenceIsNull
[39m230║ [36m{
[39m231║     [39mfilteredOwner[36m: [39mJoinSource[36m[[34m0[36m..[34m1[36m][36m;
[39m232║     [39mfilteredNotes[36m: [39mNote[36m[[34m0[36m..[34m*[36m][36m;
[39m234║     [35mrelationship [39mNote[36m.[39mreferenceIsNullOwner [35m!= [35mnull
[39m   ║ [31m                 ^^^^^^^^^^^^^^^^^^^^^^^^^
[39m235║ [36m}
[m
[36mLocation:  [mStorageErrorTest.klass:234:18[m
[36mFile:      [mStorageErrorTest.klass[m
[36mLine:      [m234[m
[36mCharacter: [m18
═════════════════════════════════════════════════════════════════════════════════════════════
```
