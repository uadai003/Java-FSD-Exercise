#!/bin/sh
set -eu
cd "$(dirname "$0")"
mkdir -p out
find src -name '*.java' > sources.txt
javac --release 17 -encoding UTF-8 -d out @sources.txt
java -Dfile.encoding=UTF-8 -cp out com.ridehailing.app.ChennaiRideApp
java -Dfile.encoding=UTF-8 -cp out com.ridehailing.check.SelfCheck
