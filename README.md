# pnChatFilter

**pnChatFilter** — комплексный фильтр чата для **Paper-серверов Minecraft**.
Плагин блокирует рекламу, IP-адреса, ссылки, капс, нестандартные UTF-символы и запрещённые слова.

Фильтрация работает не только для обычного чата, но и для:

* личных сообщений
* команд
* табличек

Модераторы получают уведомления о каждом нарушении в реальном времени.

---

# Возможности

* Блокировка IP-адресов
* Фильтрация рекламы и ссылок
* Антикапс
* Блокировка нестандартных UTF-символов
* Фильтр запрещённых слов
* Белый список разрешённых слов
* Проверка сообщений в командах
* Проверка текста на табличках
* Уведомления для модераторов
* Настраиваемые действия при нарушениях

---

# Команды

| Команда              | Описание                       | Право                |
| -------------------- | ------------------------------ | -------------------- |
| `/chatfilter`        | Показать версию и режим работы | `pnchatfilter.admin` |
| `/chatfilter reload` | Перезагрузить конфиг           | `pnchatfilter.admin` |

Алиасы:

```
/cf
/pcf
```

---

# Права

| Право                     | Описание                          | По умолчанию |
| ------------------------- | --------------------------------- | ------------ |
| pnchatfilter.admin        | Доступ к командам плагина         | op           |
| pnchatfilter.moder        | Получать уведомления о нарушениях | false        |
| pnchatfilter.bypass.all   | Обход всех фильтров               | false        |
| pnchatfilter.bypass.ads   | Обход фильтра IP                  | false        |
| pnchatfilter.bypass.caps  | Обход антикапса                   | false        |
| pnchatfilter.bypass.utf   | Обход UTF фильтра                 | false        |
| pnchatfilter.bypass.words | Обход фильтра слов                | false        |

---

# Конфигурация

## settings — основной режим

```yml
settings:
  mode: "replacement"
  replacement: "*"
```

| Параметр    | Описание                                                 |
| ----------- | -------------------------------------------------------- |
| mode        | replacement — заменить слово, delete — удалить сообщение |
| replacement | символ замены                                            |

Рекомендуется использовать `replacement`, так как `delete` может конфликтовать с некоторыми чат-плагинами.

---

# blockIpAddress — блокировка IP

```yml
blockIpAddress:
  enable: true
  allowedIps:
    - "127.0.0.1"
    - "127 0 0 1"
    - "127,0,0,1"
```

Блокирует IP-адреса в любом формате:

```
1.2.3.4
1,2,3,4
1 2 3 4
```

---

# checkedCommands — проверяемые команды

```yml
checkedCommands:
  - "/msg $arg"
  - "/tell $arg"
  - "/broadcast"
```

`$arg` означает, что фильтруется текст после имени игрока.

Пример:

```
/msg Steve купи на mc.example.com
```

Проверяется только:

```
купи на mc.example.com
```

---

# antiCaps — антикапс

```yml
antiCaps:
  enable: true
  minLength: 4
  maxCapsPercent: 30
```

| Параметр       | Описание                    |
| -------------- | --------------------------- |
| enable         | включить фильтр             |
| minLength      | минимальная длина сообщения |
| maxCapsPercent | максимальный процент капса  |

При нарушении сообщение переводится в нижний регистр.

---

# blockUtf — блокировка нестандартных символов

```yml
blockUtf:
  enable: true
  allowedChars: "abcdefghijklmnopqrstuvwxyz"
  allowedLanguages:
    - "russian"
    - "english"
    - "european"
    - "numbers"
    - "punctuation"
```

---

# replacers — замена похожих символов

```yml
replacers:
  1:
    in: "с"
    out: "c"
```

Используется для нормализации текста.

Автоматические замены:

```
0 → o
3 → e
4 → a
@ → a
$ → s
1 → i
```

---

# bannedWords — запрещённые слова

```yml
bannedWords:
  lowTarget:
    - "блин"

  highTarget:
    - ".com"
    - "хуй"
```

| Тип        | Поведение                       |
| ---------- | ------------------------------- |
| lowTarget  | заменяется символами            |
| highTarget | сообщение полностью блокируется |

---

# allowedWords — белый список

```yml
allowedWords:
  highTarget:
    - "play.yourserver.ru"
    - "https://vk.com/yourpage"
```

Эти слова не блокируются даже если совпадают с фильтрами.

---

# moder-notify — уведомления модераторам

```yml
moder-notify:
  enabled: true
  format:
    - "§8§m                                        "
    - "§c§l⚠ §fНарушение §8| §7{source}"
    - "§7Игрок: §e{player}"
    - "§7Тип: §c{type}"
    - "§7Сообщение: §f{message}"
    - "§8§m                                        "
```

Плейсхолдеры:

| Плейсхолдер | Описание      |
| ----------- | ------------- |
| {player}    | игрок         |
| {type}      | тип нарушения |
| {message}   | сообщение     |
| {source}    | источник      |
| {world}     | мир           |

---

# actions — действия при нарушениях

```yml
actions:
  highTargetDetected:
    - "[Message] &cЗапрещённые слова!"
    - "[Sound] ENTITY_VILLAGER_NO"

  capsDetected:
    - "[Message] &eНе пиши капсом!"

  ipAddressDetected:
    - "[Message] &cIP-адрес запрещён!"
```

Типы действий:

```
[Message]
[Sound]
[Command]
[PlayerCommand]
[Title]
```

---

# Порядок проверки

Фильтры выполняются в таком порядке:

```
1 blockIpAddress
2 blockUtf
3 antiCaps
4 bannedWords
```

После первого нарушения проверка прекращается.

---

# Установка

1. Скомпилируйте плагин
2. Поместите `.jar` файл в папку `plugins`
3. Перезапустите сервер
4. Настройте `config.yml`
5. Используйте `/chatfilter reload`

---

# Совместимость

* Minecraft: Paper
* Тип: Chat Filter / Anti Advertising
* Язык: Java

---

# Поддержка

Если вы нашли баг или проблему — создайте **Issue** в репозитории.
