<p align="center">
  <img src="src/main/resources/assets/claimvector/icon.png" alt="ClaimVector logo" width="128">
</p>

<h1 align="center">ClaimVector</h1>

<p align="center">Locate a claim from your claim finder throws. A client-side Fabric mod for Minecraft 1.21.11.</p>

## How to use
1. Throw a claim finder.
2. Move at least 30 blocks away, ideally to the side, and throw another.
3. The claim's X and Z show in the top right of your screen, with the distance to it.

Press **I** to clear it. You can change the key under Options > Controls > Key Binds.

## Commands
| Command | What it does |
| --- | --- |
| `/claimvector` | Show help |
| `/claimvector mode <2\|3>` | Number of throws to use (default 2) |
| `/claimvector distance <16-500>` | Minimum distance between throws (default 30) |
| `/claimvector precision <low\|medium\|high>` | How much of each flight is needed (default medium) |
| `/claimvector reset` | Clear throws and coordinates |
| `/claimvector status` | Show current settings |

## Install
1. Install [Fabric Loader](https://fabricmc.net/use/) and [Fabric API](https://modrinth.com/mod/fabric-api) for 1.21.11.
2. Put the ClaimVector jar in your `mods` folder.

## Build from source
You need Java 21.

```
git clone https://github.com/meeyanna/Claim-Vector.git
cd Claim-Vector
```

Then run `gradlew.bat build` on Windows, or `./gradlew build` on macOS and Linux. The jar is created in `build/libs`.

## License
Do anything you like with ClaimVector. No credit needed. See [LICENSE](LICENSE) (0BSD).

The parts that come from EyeVector stay under its MIT License, so keep [LICENSE-EyeVector](LICENSE-EyeVector) with any copy.

## Credit
Based on [EyeVector](https://github.com/lily4093-ai/EyeVector) by lily4093-ai, used under the MIT License (see [LICENSE-EyeVector](LICENSE-EyeVector)).

*ClaimVector is designed specifically for lifesteal.net, and it is allowed on that server. It is not affiliated with or endorsed by lifesteal.net.*
