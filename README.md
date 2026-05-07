# Java Chat Project

Simple client-server chat application in Java (Swing client + socket server).

## Project Structure

- `chat_srv/ChatSrv.java` - chat server
- `chat_cl/Client.java` - chat client GUI

## Requirements

- Java JDK 8 or newer
- Terminal on Windows (PowerShell or CMD)

## Compile

From the project root:

```powershell
javac chat_srv\ChatSrv.java
javac chat_cl\Client.java
```

## Run

1. Start the server:

```powershell
java chat_srv.ChatSrv
```

2. Start one or more clients (in separate terminals):

```powershell
java chat_cl.Client
```

3. Enter a username when prompted.

## How to Use

- Send a public message:
  - Type in the bottom text field and press Enter.

- Exit chat:
  - Submit an empty line in the input field and confirm exit.

- Save current chat to file:
  - Click `Save Chat`.
  - Choose a destination file (`.txt` extension is appended automatically if missing).

- Show connected users:
  - Click `Users`.
  - The server replies with currently connected usernames.

- Send a private message:
  - Click `Private Msg`.
  - Provide recipient username and message in prompts.
  - Private message format on the server side: `/pm <user> <message>`.

## Notes

- Server listens on port `9393`.
- Server now handles clients via a fixed thread pool.
- Public chat behavior remains unchanged; new features are additive.
