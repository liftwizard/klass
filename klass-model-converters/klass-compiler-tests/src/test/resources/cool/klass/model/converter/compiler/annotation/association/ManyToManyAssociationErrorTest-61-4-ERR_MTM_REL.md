```ansi
════════════════════════════════════════ [35mERR_MTM_REL[m ════════════════════════════════════════
[31mError: Many-to-many association 'WithRelationship' must not declare a relationship.[m

At (ManyToManyAssociationErrorTest.klass:61:5)

[39m 1║ [35mpackage [39mdummy
[39m56║ [35massociation [39mWithRelationship
[39m57║ [36m{
[39m58║     [39marticles[36m: [39mArticle[36m[[34m0[36m..[34m*[36m][36m;
[39m  ║ [31m                     [38;5;8m------
[39m59║     [39mtopics  [36m: [39mTopic[36m[[34m0[36m..[34m*[36m] [32mowned[36m;
[39m  ║ [31m                   [38;5;8m------
[39m61║     [35mrelationship [32mthis[36m.[39mid [35m== [39mTopic[36m.[39mid
[39m  ║ [31m    ^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^
[39m62║ [36m}
[m
[36mLocation:  [mManyToManyAssociationErrorTest.klass:61:5[m
[36mFile:      [mManyToManyAssociationErrorTest.klass[m
[36mLine:      [m61[m
[36mCharacter: [m5
═════════════════════════════════════════════════════════════════════════════════════════════
```
