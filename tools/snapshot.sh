#!/usr/bin/env bash
# 工作前存档：提交当前改动并打回退标签
# 用法：./tools/snapshot.sh "做了什么"
set -e
cd "$(dirname "$0")/.."

MSG="${1:-wip}"
if [ -n "$(git status --porcelain)" ]; then
  git add -A
  git -c user.name="snapshot" -c user.email="snapshot@local" commit -q -m "$MSG"
  echo "已提交：$MSG"
else
  echo "工作区干净，无需提交"
fi

TAG="snap-$(date +%Y%m%d-%H%M%S)"
git tag -a "$TAG" -m "$MSG"
echo "回退点：$TAG"
git log --oneline | head -3
