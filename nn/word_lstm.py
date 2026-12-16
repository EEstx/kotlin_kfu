import re
from collections import Counter
import torch
import torch.nn as nn
from torch.utils.data import Dataset, DataLoader

# --- 1. Токенизация и словарь ---
def tokenize(text: str) -> list[str]:
    """Разбивает текст на слова и отдельные знаки препинания."""
    return re.findall(r"[а-яА-ЯёЁa-zA-Z0-9]+|[.,!?;:\-—]", text.lower())


def build_vocab(tokens: list[str], min_freq: int = 1):
    counts = Counter(tokens)
    vocab = ["<UNK>"] + [w for w, c in counts.items() if c >= min_freq]
    word2idx = {w: i for i, w in enumerate(vocab)}
    idx2word = {i: w for i, w in enumerate(vocab)}
    return word2idx, idx2word


# --- 2. Датасет со скользящим окном ---
class WordTextDataset(Dataset):
    def __init__(self, token_ids: list[int], seq_len: int):
        self.token_ids = token_ids
        self.seq_len = seq_len

    def __len__(self):
        return max(0, len(self.token_ids) - self.seq_len)

    def __getitem__(self, idx):
        x = torch.tensor(self.token_ids[idx : idx + self.seq_len], dtype=torch.long)
        y = torch.tensor(self.token_ids[idx + 1 : idx + self.seq_len + 1], dtype=torch.long)
        return x, y


# --- 3. Модель LSTM ---
class WordLSTM(nn.Module):
    def __init__(self, vocab_size: int, embed_dim: int = 64, hidden_dim: int = 128, num_layers: int = 2):
        super().__init__()
        self.embedding = nn.Embedding(vocab_size, embed_dim)
        self.lstm = nn.LSTM(
            embed_dim,
            hidden_dim,
            num_layers=num_layers,
            batch_first=True,
            dropout=0.2 if num_layers > 1 else 0.0,
        )
        self.fc = nn.Linear(hidden_dim, vocab_size)

    def forward(self, x, hidden=None):
        emb = self.embedding(x)
        out, hidden = self.lstm(emb, hidden)
        logits = self.fc(out)
        return logits, hidden


# --- 4. Генерация продолжения текста ---
@torch.no_grad()
def generate_text(
    model: WordLSTM,
    prompt: str,
    word2idx: dict[str, int],
    idx2word: dict[int, str],
    max_words: int = 30,
    temperature: float = 0.8,
    device: str = "cpu",
) -> str:
    model.eval()
    tokens = tokenize(prompt)
    ids = [word2idx.get(t, 0) for t in tokens]
    if not ids:
        ids = [1 if len(word2idx) > 1 else 0]

    input_seq = torch.tensor([ids], dtype=torch.long, device=device)
    logits, hidden = model(input_seq)

    generated = list(tokens)
    next_logits = logits[0, -1] / max(temperature, 1e-5)

    for _ in range(max_words):
        probs = torch.softmax(next_logits, dim=-1)
        next_id = torch.multinomial(probs, num_samples=1).item()
        next_word = idx2word[next_id]
        if next_word != "<UNK>":
            generated.append(next_word)

        next_input = torch.tensor([[next_id]], dtype=torch.long, device=device)
        logits, hidden = model(next_input, hidden)
        next_logits = logits[0, -1] / max(temperature, 1e-5)

    # Склеиваем слова без лишнего пробела перед знаками препинания
    result = ""
    for tok in generated:
        if tok in ".,!?;:" or not result:
            result += tok
        else:
            result += " " + tok
    return result


# --- 5. Обучение и проверка ---
if __name__ == "__main__":
    # Для реального обучения лучше загрузить файл с текстом (от 50 КБ и больше):
    # with open("corpus.txt", "r", encoding="utf-8") as f:
    #     corpus = f.read()
    corpus = """
    Вечером ветер стих, и над старым городом зажглись первые фонари.
    Маленький трамвай медленно катился по тихой улице мимо книжных лавок.
    В окне углового дома горел тёплый свет, и кто-то играл на старом пианино.
    Вечером люди возвращались домой, обсуждая новости и планы на завтра.
    Тихий дождь начал стучать по крышам, а фонари отражались в мокром асфальте.
    Маленький кот сидел под навесом книжной лавки и смотрел на проходящий трамвай.
    """ * 8  # Повтор только для демонстрации на мини-тексте

    device = "cuda" if torch.cuda.is_available() else "cpu"
    tokens = tokenize(corpus)
    word2idx, idx2word = build_vocab(tokens)
    token_ids = [word2idx[t] for t in tokens]

    seq_len = min(8, len(token_ids) - 1)
    dataset = WordTextDataset(token_ids, seq_len=seq_len)
    loader = DataLoader(dataset, batch_size=16, shuffle=True)

    model = WordLSTM(vocab_size=len(word2idx), embed_dim=64, hidden_dim=128, num_layers=2).to(device)
    optimizer = torch.optim.Adam(model.parameters(), lr=0.005)
    criterion = nn.CrossEntropyLoss()

    epochs = 40
    for epoch in range(1, epochs + 1):
        model.train()
        total_loss = 0.0
        for x, y in loader:
            x, y = x.to(device), y.to(device)
            optimizer.zero_grad()
            logits, _ = model(x)
            loss = criterion(logits.reshape(-1, len(word2idx)), y.reshape(-1))
            loss.backward()
            nn.utils.clip_grad_norm_(model.parameters(), max_norm=1.0)
            optimizer.step()
            total_loss += loss.item()

        if epoch % 10 == 0 or epoch == 1:
            print(f"Epoch {epoch:02d}/{epochs} | Loss: {total_loss / len(loader):.4f}")

    seed = "Вечером ветер стих"
    print("\nЗатравка:", seed)
    print("Продолжение:", generate_text(model, seed, word2idx, idx2word, max_words=25, temperature=0.7, device=device))
