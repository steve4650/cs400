#!/usr/bin/env bash

echo "Content-type: text/html"
echo ""
java -cp target/classes/src WebApp "${QUERY_STRING:-no:args}" 2>&1
