```ansi
════════════════════════════════════════ [35mERR_MTM_MUL[m ════════════════════════════════════════
[31mError: Unowned end 'Book.authors' of many-to-many association 'UnownedEndRequired' must be optional.[m

At (ManyToManyAssociationErrorTest.klass:92:20)

[39m 1║ [35mpackage [39mdummy
[39m90║ [35massociation [39mUnownedEndRequired
[39m91║ [36m{
[39m92║     [39mauthors[36m: [39mAuthor[36m[[34m1[36m..[34m*[36m][36m;
[39m  ║ [31m                   ^^^^^^
[39m93║     [39mbooks  [36m: [39mBook[36m[[34m1[36m..[34m*[36m] [32mowned[36m;
[39m94║ [36m}
[m
[36mLocation:  [mManyToManyAssociationErrorTest.klass:92:20[m
[36mFile:      [mManyToManyAssociationErrorTest.klass[m
[36mLine:      [m92[m
[36mCharacter: [m20
═════════════════════════════════════════════════════════════════════════════════════════════
```
