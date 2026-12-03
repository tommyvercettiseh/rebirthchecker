# Rebirth Checker Android

Native Android-app met een echte verplaatsbare homescreen-widget.

## Eenmalig instellen

1. Open de app.
2. Kies de map die op dat moment speelt.
3. Vul de resterende minuten en seconden in.
4. Tik op **KALIBREER & START**.
5. Voeg daarna **Rebirth Checker** toe via de widgetkiezer van Android.

De kalibratie wordt gekoppeld aan een absolute systeemtijd. Daardoor blijft de rotatie doorlopen wanneer de app gesloten is, de telefoon opnieuw wordt gestart of je de widget later opnieuw toevoegt.

## Widget

De widget toont continu:
* huidige map
* live aftellende tijd
* volgende map

Rebirth Island wordt groen gemarkeerd.

De standaardrotatie is Rebirth Island, Fortune's Keep en Haven's Hollow, met 10 minuten per map.

Op recente Android-versies kan één keer toestemming voor exacte alarmen worden gevraagd. Daarmee kan de widget precies op het moment van een mapwissel verversen.


## Rotatie bijwerken zonder nieuwe APK

Online rotatie ophalen leest `config/rotation.json` via HTTPS. Versie, mapnamen en duur worden gecontroleerd; na een voorbeeld pas je de configuratie expliciet toe en kalibreer je opnieuw. Twee tot twaalf maps worden ondersteund. Een mislukte download verandert de bestaande gegevens niet. De JSON bevat alleen gegevens, geen uitvoerbare code.

De actuele Android-bron staat alleen in `android/`. De oude archiefworkflows zijn vervangen door een verwijzing. Testbuilds en ondertekende releases hebben elk één actuele workflow; de release gebruikt VERSION en de gedeelde signing/metadata-action.
