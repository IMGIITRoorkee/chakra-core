#!/bin/bash

sbt dist
rm -rf "./target/universal/chakra-core-0.2.0-SNAPSHOT"
cd ./target/universal/
unzip "./chakra-core-0.2.0-SNAPSHOT.zip"
cd ../../
