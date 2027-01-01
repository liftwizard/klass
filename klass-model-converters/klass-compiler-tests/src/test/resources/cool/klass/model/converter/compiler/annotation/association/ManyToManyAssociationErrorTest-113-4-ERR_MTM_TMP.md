```ansi
════════════════════════════════════════ [35mERR_MTM_TMP[m ════════════════════════════════════════
[31mError: Many-to-many association 'MixedTemporality' must relate two systemTemporal classes or none, but 'Event' is systemTemporal and 'Venue' is not.[m

At (ManyToManyAssociationErrorTest.klass:113:5)

[39m  1║ [35mpackage [39mdummy
[39m112║ [35mclass [39mEvent
[39m   ║ [31m      [38;5;8m-----
[39m113║     [32msystemTemporal
[39m   ║ [31m    ^^^^^^^^^^^^^^
[39m114║ [36m{
[39m116║ [36m}
[39m118║ [35mclass [39mVenue
[39m   ║ [31m      ^^^^^
[39m119║ [36m{
[39m121║ [36m}
[39m123║ [35massociation [39mMixedTemporality
[39m124║ [36m{
[39m125║     [39mevents[36m: [39mEvent[36m[[34m0[36m..[34m*[36m][36m;
[39m   ║ [31m            [38;5;8m-----
[39m126║     [39mvenues[36m: [39mVenue[36m[[34m0[36m..[34m*[36m] [32mowned[36m;
[39m   ║ [31m            [38;5;8m-----
[39m127║ [36m}
[m
[36mLocation:  [mManyToManyAssociationErrorTest.klass:113:5[m
[36mFile:      [mManyToManyAssociationErrorTest.klass[m
[36mLine:      [m113[m
[36mCharacter: [m5
═════════════════════════════════════════════════════════════════════════════════════════════
```
