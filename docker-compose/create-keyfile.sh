#!/bin/bash
mkdir -p keyfile
openssl rand -base64 756 > keyfile/mongo-keyfile
chmod 400 keyfile/mongo-keyfile
sudo chown 999:999 keyfile/mongo-keyfile