# Magic The Gathering Collection
## Goal for this project:
My goal for this project is to create a Java application that allows a user to store their magic the gathering cards into a collection. From which they can create and manage a series of subcollections as well as built and partially built decks, with this in mind there are some limitations to this project that I am aware of.
The first limitation is that of storage, I have chosen to store all of the cards in a JSON file, while this is fine for small-scale implementations this is a very limiting factor when trying to scale upwards so when scaling this project this is the main hurdle to overcome.

With this project the main idea is for a user to have a main collection representing their physical collection of cards in total. The user is then able to add cards to subcollections and decks. 
- A subcollection is a set of cards that have something the user thinks makes the cards in the subcollection unique i.e. the subcollection could be all the mono-blue cards they own or all cards that reference Urza.
- A deck is limited to the format the deck is built for. Let's look at a commander deck, commander decks allow 1 commander and 99 other cards, and a set of reserve cards. The user would be given a choice of all cards that are in their collection that can be a commander, then they may add cards to the deck as long as they are within the commander's colour identity, they can then add a set of reserve cards if they wish and a selection of tokens that are used in the deck.
- The user should be able to get statistics on their collection for example total number of cards, number of each type of card, mana cost averages etc etc.
<br>

## Insiration:
1) Most of my inspiration came from a mix of doing a previous project with a similar idea in python, this was purely text based so had its limitations as it would basically become a massive wall of text.  
2) The second came from [Arkidekt.com](https://archidekt.com) it's a web-based deck building site that allows users to create decks and add cards to their collection; it is an amazing site that millions of players use including myself. the idea of being able to save a collection and put together "subcollections" decks sparked my interest in my undertaking of this project.  
3) The third is my own enjoyment of putting together a collection of items and tracking what I do and not have so this idea builds into what I love doing
<br>

## Proper breakdown of the main idea 
- Need to extend idea


<br>
## Improvements
- will add to this list after the main idea is finalised



Reformat - 
collapsible menu that has a selection of choices, 
- file saving: allows the user to choose a destination folder, change the name of the folder etc
- Collections: have three selectable "boxes" where Main Collection, subcollections and Decks are shown then have a collapsable list for subcollections and Decks where the aforementioned name is displayed i.e. Subcollections <  +  . the < is the dropdown folder and + is for adding more subcollections then if you have the subcollection: All Blue Cards starting with B   [edit]  is displayed where you can select edit allowing you to change the name, delete it i.e. edit it
