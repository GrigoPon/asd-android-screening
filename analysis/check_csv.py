import sys
import pandas as pd

path = sys.argv[1]
df = pd.read_csv(path)

print(df.head())
print()
print(df.event_type.value_counts())
print()
moves = df[df.event_type == "MOVE"]
print(moves.timestamp_ms.diff().describe())
print("is_error:", df.is_error.mean())
