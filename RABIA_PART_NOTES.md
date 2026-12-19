# Rabia's part (done by Tooba)

Screens: Splash, Onboarding (3 pages, shown once), Home, Learn Signs (search + category filters),
Sign Detail, plus a new app icon and two reusable components (AppLogo, ScreenHeader).

## Sign pictures (optional)
Put an image in app/src/main/res/drawable/ named sign_<id>.jpg or .png (all lowercase), for example
sign_hello.jpg, sign_thankyou.png. The Sign Detail screen shows it automatically.
IDs: hello, bye, thankyou, please, morning, night, yes, no, fine, where, who, why, wait, hungry, water.

## Important for Tayyaba
The classifier returns the id as the label ("thankyou"). To show nice text, use
SignCatalog.byId(prediction.label)?.label ?: prediction.label  ->  "Thank you"
