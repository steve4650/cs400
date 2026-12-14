#!/usr/bin/env bash

echo "Content-type: text/html"
echo ""
mvn exec:java -Dexec.args="${QUERY_STRING:-no:args}" 2>&1
