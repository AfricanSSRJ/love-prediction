from pathlib import Path
import zipfile


ROOT = Path(".")
OUT = Path("love-prediction-wechat-deploy-posix-20260617.zip")
INCLUDE = [
    ".env.example",
    ".gitattributes",
    ".gitignore",
    ".mvn",
    "Dockerfile",
    "README.md",
    "mvnw",
    "mvnw.cmd",
    "pom.xml",
    "src",
    "tools",
]
SKIP_DIRS = {".git", ".idea", ".gradle", "target", "gradle"}
SKIP_SUFFIXES = {".pptx", ".xlsx", ".log"}
SKIP_NAMES = {
    "love-prediction-github-upload.zip",
    "love-prediction-source-clean.zip",
    "love-prediction-wechat-deploy-20260617.zip",
    OUT.name,
}


def should_include(path: Path) -> bool:
    if any(part in SKIP_DIRS for part in path.parts):
        return False
    if path.suffix in SKIP_SUFFIXES:
        return False
    if path.name in SKIP_NAMES:
        return False
    return True


def collect_files():
    files = []
    for item in INCLUDE:
        path = ROOT / item
        if not path.exists():
            continue
        if path.is_file():
            if should_include(path):
                files.append(path)
            continue
        for child in path.rglob("*"):
            if child.is_file() and should_include(child):
                files.append(child)
    return files


def main():
    files = collect_files()
    with zipfile.ZipFile(OUT, "w", zipfile.ZIP_DEFLATED) as archive:
        for file in files:
            archive.write(file, file.as_posix())
    names = [file.as_posix() for file in files]
    print(OUT.resolve())
    print(f"files={len(files)}")
    print(f"contains_secret={'src/main/resources/application-secret.properties' in names}")
    print(f"contains_git={any(name.startswith('.git/') for name in names)}")
    print(f"contains_target={any(name.startswith('target/') for name in names)}")


if __name__ == "__main__":
    main()
