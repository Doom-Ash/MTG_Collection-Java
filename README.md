# Magic: The Gathering Collection Manager

## Table of Contents

1. Project Goal
2. Project Overview
3. Inspiration
4. Collection System
   - Main Collection
   - Subcollections
   - Decks
   - Statistics
5. Data Storage
6. User Interface Design
7. Known Limitations
8. Future Improvements

---

# Project Goal

The goal of this project is to create a Java application that allows users to store and manage their Magic: The Gathering card collections.

The application will provide users with a central collection containing all cards they own, while also allowing them to organise those cards into smaller collections and playable decks. The system is designed to help users track ownership, organise cards based on custom criteria, and construct decks using only the cards available in their collection.

---

# Project Overview

The application revolves around a central card collection representing the user's entire physical Magic: The Gathering collection.

From this collection, users can create and manage:

- Subcollections
- Decks
- Collection statistics and reports

This allows users to organise cards without losing track of which cards belong to their primary collection.

---

# Inspiration

### Previous Python Project
My initial inspiration for this project came from a previous collection-management project I developed in Python. While functional, the application was entirely text-based, making it difficult to navigate large collections and resulting in overwhelming amounts of text being displayed to the user.


### Archidekt
Another source of inspiration was [Archidekt](https://archidekt.com), a web-based deck-building platform widely used by the Magic: The Gathering community.

Archidekt allows users to create decks, manage collections, and organise cards in a clear and intuitive interface. Many of the collection management concepts used in this project were inspired by features available on that platform.


### Personal Interest
I enjoy collecting and cataloguing magic the gathering cards and keeping track of what I own within my own collection. Creating a collection management system combines my interests in software development, data organisation, and magic the gathering.

---

# Collection System

## Main Collection

The Main Collection contains every card owned by the user.

All cards entered into the application are stored here first before being organised into subcollections or decks.

### Features

- Add cards
- Remove cards
- Search cards
- Sort cards
- View collection statistics

---

## Subcollections

Subcollections allow users to group cards based on custom criteria.

Examples include:

- All blue cards
- Cards that reference Urza
- Cards from a specific set
- Trade binder cards
- Favourite cards

Users may create as many subcollections as they wish.

### Subcollection Management

Users should be able to:

- Create subcollections
- Rename subcollections
- Delete subcollections
- Add cards to subcollections
- Remove cards from subcollections

---

## Decks

Decks represent playable Magic: The Gathering decks built from cards available within the user's collection.

The initial focus will be Commander decks.

### Commander Deck Rules

Commander is the primary deck format that this application will support. A Commander deck consists of one legendary creature (or other card with the ability to be a commander) and ninety-nine additional cards, resulting in a one hundred card deck.

#### Commander Selection

The first step when creating a deck is selecting a commander. The user will be presented with all cards in their collection that are eligible to be used as a commander.

Once a commander has been selected, the application should store:

- Commander name
- Colour identity
- Mana value
- Card types
- Deck name

The commander will determine which cards are legal additions to the deck.

#### Colour Identity Validation

Every card added to the deck must fall within the commander's colour identity.

For example:

- A mono-blue commander may only contain colourless and blue cards.
- A blue-black commander may contain blue, black, colourless, and multicolour cards containing only those colours.
- A five-colour commander may contain cards of any colour.

If a user attempts to add an illegal card, the application should:

- Prevent the card from being added.
- Display a warning message explaining why the card is illegal.
- Highlight which colour(s) violate the commander's colour identity.


#### Reserve Cards

Users should be able to maintain a reserve list of cards that they may wish to swap into the deck in the future.

Reserve cards should:

- Be stored alongside the deck.
- Not count toward the one hundred card limit.
- Follow the commander's colour identity restrictions.
- Be viewable separately from the main deck list.

#### Tokens

Many Commander decks create creature, artifact, treasure, clue, food, or other token permanents.

The application should allow users to attach a token list to a deck so they can quickly identify which tokens are required when playing.

Each token entry may contain:

- Token name
- Quantity
- Power/Toughness (where applicable)
- Colour
- Token type

### Deck Statistics

The application should generate useful statistics to help users analyse and improve their decks.

Potential statistics include:

#### - Mana Curve

Display the number of spells at each mana value to help users determine whether their deck has a balanced mana curve.

#### - Card Type Distribution

Display totals for:

- Creatures
- Instants
- Sorceries
- Enchantments
- Artifacts
- Planeswalkers
- Battles
- Lands

#### - Colour Distribution

- Display the number of cards of each colour within the deck.

#### - Mana Production

Track the amount of mana-producing cards by colour to help identify potential mana-fixing issues.

#### - Deck Value

Calculate the total monetary value of the deck based on stored card pricing information.

### Deck Legality Checker

Each deck should include an automated legality checker that verifies:

- Exactly one commander is selected.
- The deck contains one hundred total cards including the commander.
- All non-basic cards follow singleton restrictions.
- Every card falls within the commander's colour identity.
- No banned cards are present.
- The cards are legal for the Commander format.

Any violations should be clearly displayed to the user together with recommendations for resolving the issue.

# Data Storage

The project currently uses JSON files for data storage.

JSON provides a simple and readable format that is well suited for smaller projects and prototypes.

### Benefits

- Easy to read
- Easy to debug
- Easy to implement

### Drawbacks

As the collection grows, JSON becomes less efficient because the entire collection may need to be loaded into memory.

A future version of the project may migrate to a database solution such as:

- SQLite
- MySQL
- PostgreSQL

---

# User Interface Design

## Main Navigation Menu

The application will feature a collapsible navigation system that allows users to quickly access different parts of their collection.

### File Management

Options include:

- Save collection
- Save As
- Select save location
- Rename collection file
- Load collection

### Collections Panel

The collections section should present three primary categories:

- Main Collection
- Subcollections
- Decks

Example:

```text
Collections

Main Collection
├── Subcollections ▼
│   ├── All Blue Cards  [Edit]
│   ├── Urza Cards      [Edit]
│   └── Trade Binder    [Edit]
└── Decks ▼
    ├── Urza Commander  [Edit]
    └── Sliver Swarm    [Edit]
```

# Known limitations

## Storage Scalability

The largest current limitation is the use of JSON files for data storage.

While suitable for small collections, JSON storage may become inefficient when dealing with extremely large collections containing tens of thousands of cards.

Future versions should consider migrating to a relational database.

# Future Improvements

The following improvements are planned for future iterations
- Collection value tracking
- Card image support
- Import/export Functionality
- Database integration

more improvement will be added as the project design becomes finalised