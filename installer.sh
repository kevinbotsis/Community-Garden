#!/bin/bash

# Please don't remove the escape () characters!!
# They change terminal colors.

# Change output encoding to UTF-8 (normally Ascii)
# Used to print the smiley
echo -e "[36m"
echo "  ██  ██  ██████    ██  ██"
echo "  ██████    ██"
echo "  ██  ██    ██    ██      ██"
echo "  ██  ██  ██████    ██████"
echo ""
echo -e "[94mThis is our U-Fund Project. Gimme a sec and I'll start it up for you."
echo -e "[90mNo AI was used in the making of this project.[0m"
echo ""
# Including this batch file! Made with love by Kyle.

# Grab the repo from a custom Git server.
# Or, if it already exists, skip this step.
authkey="a5d294cbc18704e2469e52f947fdec63ab908531"
reponame="team-project-rit-swen-261-02-2b"

echo -e "[33mDO YOU ALREADY HAVE GIT, JAVA 21, ANGULAR 20, AND A WEB BROWSER INSTALLED?"
echo -e "If not, you gotta do that. Come on, I can't do *everything* for you man.[0m"
echo ""
read -p "Press Enter to continue..."
echo ""
echo "Okay, let's see what we have here..."
echo ""

installed=0
if [ -d "ufund-api" ] || [ -d "$reponame" ]; then
	installed=1
fi

if [ "$installed" -eq 1 ]; then
	# Nothing doing unless you buy something!
	echo -e "[32mOh, wow, you've already got the project installed?"
	echo -e "I'll just run it then. Yippee![0m"
	echo ""
	cd "$reponame" 2>/dev/null || true
else
	# Install such.
	echo -e "[93mLooks like you haven't installed the project yet. That's fine, that's my job.[0m"
	echo ""
	echo -e "[95mFirst, I'm gonna clone the repo.[90m"
	git clone "http://$authkey@git.thatonenerd.net/That-One-Nerd/$reponame.git"
	cd "$reponame"
	echo ""
	echo -e "[92mNice! Now let's install required packages.[0m"
	cd "ufund-ui/angular-ufund-ui/"
	# For some reason, "call" is required here, otherwise the batch script
	# prematurely terminates. Really odd issue, and it seems to be an NPM
	# thing, not a batch thing. See https://github.com/npm/npm/issues/2938
	npm install
	echo ""
	echo -e "[92mGreat![0m"
	cd ../..
fi

echo -e "[95mLet's get going, shall we?"
echo -e "[90mDon't mind my command prompts...[0m"
echo ""

echo -e "[94mStarting API...[0m"
cd ufund-api/
mvn clean compile exec:java &
cd ..

echo -e "[94mStarting UI...[0m"
cd ufund-ui/angular-ufund-ui/
ng serve --open &
cd ../..

echo ""
echo -e "[32mCool! You should be good to go. The website should be hosted at"
echo -e "    [36m---> [5;93mhttp://localhost:4200/ [25;36m<---"
echo -e "[32mbut a website should also open automatically.[0m"
echo ""
echo "Have fun!!"
echo ""
# Cool thumbs up. Referenced this image from shutterstock, but the ascii is my own.
# https://www.shutterstock.com/shutterstock/photos/2194289849/display_1500/stock-vector-thumbs-up-vector-sticker-peel-old-school-computer-graphic-style-pixel-art-bit-isolated-vector-2194289849.jpg
echo "       █▀▄"
echo "       █ █"
echo "      █  ▀▄▄▄▄▄"
echo "  ▄▄▄▀    ▄▄▄▄▄█"
echo "  █  █   █      █"
echo "  █  █   █▀▀▀▀▀█"
echo "  █  █   █▄▄▄▄▄▀"
echo "  ▀▀▀▄▄▄█▄▄▄▄▄▀"
echo ""

read -p "Press Enter to continue..."
