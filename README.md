# rezka-tv
android tv hdrezka client

[русский ридми](README_RU.md)

[russian readme](README_RU.md)

note: this project was build using ai, not entire project of course but it was still used for couple of aspects (like optimization and extensions)

note 2: i am not responsible for any damages and i respect authors of hdrezka and authors of utilities/extensions used in the project, sole purpose of this project is to make the web site work on low end tv sticks

note 3: all ai written code was reviewed by a human being (me/forkchan)

note 4: some tv's may need debloating to work properly with this app, recomended free ram: 450Mib, minimum free ram: 330Mib 

assets used:

ublock origin
https://github.com/gorhill/uBlock
 / 
https://addons.mozilla.org/firefox/downloads/latest/ublock-origin/latest.xpi

gradle
https://services.gradle.org/distributions/gradle-8.13-bin.zip

gecko engine
(could not find proper link)

# features
+ embedded ad block (ublock origin)
+ optimizations so app runs on very low end android devices
+ log in support
+ pointer/cursor for navigation

# etc

what web engine does the app use?
gecko engine (from firefox)

how does the app block ads?
it uses ublock origin extension (https://github.com/gorhill/uBlock)

what programming language does the app use?
java and kotlin

# installing

there are 2 ways to install:

`method 1:`
+ connect tv trough cable to your pc and get the app apk
+ execute in terminal: adb install rezkatv.apk

`done`

`method 2:`
+ get the app apk
+ throw the apk file to your tv
+ install the app on the tv itself

`done`

# building

to build first make sure you are in a linux enviroment and have these packages:
default-jdk-headless wget unzip adb

then clone the repository and open terminal, after which type this string in terminal: sh build.sh

build script will build the app and then you only need to side load the app onto your tv
