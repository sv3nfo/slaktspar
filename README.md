# Släktspår

[Videoredovisning](https://funet-my.sharepoint.com/:f:/g/personal/3kdyhapp26_forssv_folkuniversitetet_nu/cgocTig0ZDAYQLcaWw9J_v3eEgUB7mHylkyqguKxguL7WzuiQA)

Examinationsuppgift 1 i kursen Androidutveckling, MA26.

## Om appen

Eftersom jag själv håller på med släktforskning tänkte jag att jag lika gärna kunde göra en app som jag faktiskt skulle kunna ha användning för.

När man släktforskar är det inte alltid man har alla uppgifter om en person på en gång. Man kanske har hittat ett födelsedatum men ännu inte hittat personen i dödboken, eller så har man uppgifter som man behöver kontrollera mot originalkällan.

Tanken med Släktspår är att kunna lägga till personer som man behöver forska vidare på och hålla reda på vilka man redan har granskat. Jag ville också kunna lägga in direktlänkar till exempelvis kyrkböcker hos Riksarkivet så att jag enkelt kan gå tillbaka till källan.

Som det är nu sparas inte uppgifterna permanent, men det är något jag skulle vilja bygga vidare på framöver.

## Felsökning

När jag lade till stöd för ViewModel i Compose fick jag felet `Unresolved reference 'viewmodel'` i `app/build.gradle.kts`. Samtidigt varnade Android Studio för att jag inte använde biblioteket som jag precis hade lagt till i `gradle/libs.versions.toml`.

Jag kollade först att jag hade stavat rätt i båda filerna. Sedan körde jag `:app:compileDebugKotlin` i Gradle. Efter det försvann felet och jag kunde använda `viewModel()` i appen.

## Hjälpmedel

Jag har använt mig av studieguiden och AI som hjälp under arbetet med appen.

Jag började med att bolla lite idéer med AI om hur jag skulle kunna anpassa uppgiften till mitt intresse för släktforskning. Ganska snabbt var jag uppe i betydligt fler funktioner än vad som egentligen behövdes för uppgiften, så jag fick begränsa mig en del.

Jag har även fått hjälp av AI med att strukturera projektet. Jag delade upp arbetet i mindre delar och testade appen mellan varje commit innan jag gick vidare till nästa steg.

Det jag framför allt uppskattar med AI är att jag kan ställa följdfrågor och få saker förklarade på olika sätt när jag inte riktigt förstår hur något fungerar.
