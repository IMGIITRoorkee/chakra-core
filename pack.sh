#!/bin/bash

sbt dist
rm -rf "./target/universal/cms-transpiler-0.1.0-SNAPSHOT"
cd ./target/universal/
unzip "./cms-transpiler-0.1.0-SNAPSHOT.zip"
cd ../../
