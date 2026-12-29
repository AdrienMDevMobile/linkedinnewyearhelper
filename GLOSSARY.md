# LinkedIn New Year Helper

Helps send a personalized New Year message to each of your LinkedIn connections, one by one.

## Language

**Connections Export**:
The `Connections.csv` file LinkedIn generates when you download your data: a few note lines, then one row per Connection.
_Avoid_: CSV, contacts file, import file

**Connection**:
One person from the Connections Export: first name, last name, profile URL, company, position.
_Avoid_: Contact, user, person, row

**Message Template**:
A named message you write once, in one or more Language Versions, with placeholders (such as `{firstName}`) that are filled in for each Connection. You can have several (up to ten), e.g. one for clients and one for friends.
_Avoid_: Canvas, template text, draft

**Language Version**:
One language's text of a Message Template: EN (English) or FR (French). A Message Template has at most one of each.
_Avoid_: Translation, variant, locale

**Message**:
A Language Version filled in for one specific Connection: the text you actually copy and send.
_Avoid_: Greeting, text

**Messaged**:
A mark on a Connection meaning you have sent them their Message. Set automatically shortly after copying their Message, unless cancelled.
_Avoid_: Done, sent, greeted

**Pending**:
A Connection without the Messaged mark: still waiting for their Message.
_Avoid_: Todo, remaining, unsent

**Reset**:
Clearing the Messaged mark from every Connection, optionally replacing all Connections with those of a new Connections Export.
_Avoid_: Re-import, clear, restart
