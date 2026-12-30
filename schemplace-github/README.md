# SchemPlace (Minecraft 1.21.11, Fabric)

Tillegg til Litematica. NB: koden er ikke kompilert eller testet ennå.

## Bygg på GitHub (uten å installere noe)
1. Lag et nytt repository på github.com.
2. Last opp alt innholdet i denne mappen, også `.github` (skjult mappe).
3. Åpne fanen Actions, velg "Bygg modden" og trykk "Run workflow".
4. Last ned `mods` når kjøringen er grønn. Legg schemplace- og litematica-jar i `mods/`, sammen med Fabric API og MaLiLib.

## Bruk
- `P`: Easy Place av/på. Hold riktig blokk, sikt på ghost-blokken og høyreklikk.
- `O`: 3×3-meny. ■ = åpen rute, ✕ = låst. Med AutoFill PÅ settes låsene når du åpner en crafter.
- Ingen items flyttes.

## Tastekonflikter
`P` er også vanillas Social Interactions, og Iris bruker `O`. Endre den andre bindingen under Controls.

## Begrensninger
- Plasserer i luften (som Litematicas Easy Place); noen servere avviser det.
- Repeater-delay, noteblock-tone o.l. settes ikke.
- Sjekk serverreglene: automatisk rotasjon kan bli tatt av anticheat.
