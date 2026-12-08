# Лабораторна робота 6

JDK 21 (повний JDK), Maven 3.9+, Git. Відкрийте папку з pom.xml в IntelliJ IDEA або VS Code.

~~~powershell
mvn.cmd clean test
mvn.cmd "-Dtest=VectorAnalysisServiceTest" test
mvn.cmd clean verify
mvn.cmd clean verify -Pcoverage-gate
Start-Process .\target\site\jacoco\index.html
git log --oneline
~~~

Фінал: 57 модульних виконань (46 із ЛР5 + 11 сервісу) та 4 інтеграційних.
mvn test запускає тільки *Test, verify додає *IT і JaCoCo.
Coverage gate: мінімум 80% LINE тільки sample.VectorAnalysisService.
HTML до і після збережено також у verification/coverage-before та coverage-after.
Покриття сервісу: до LINE 16/16, BRANCH 3/4; після LINE 16/16, BRANCH 4/4.
Для початкового порівняння покриття тест blank-id тимчасово ще не включався.

Для мутації у VectorAnalysisService замініть лише
writer.save(leftId + ":" + rightId, report);
на writer.save("WRONG", report);
Запустіть mvn.cmd clean verify. Збережіть скриншот невдачі.
Поверніть правильний рядок. Виконайте mvn.cmd clean verify -Pcoverage-gate.
Assertions не змінюйте. Мутацію не комітьте.

Вихідний стартовий ZIP ЛР6 не був прикріплений. Класи й Maven-конфігурацію створено за PDF, Vectors/Utils та 46 регресійних сценаріїв узято з власної ЛР5.
Для невказаних деталей адаптерів обрано: невідомий id -> NoSuchElementException("Vector not found: " + id), find -> Optional, size -> число записів.
AI_REVIEW містить фактичне рев’ю трьох ролей Codex. Файли Gemini підготовлено для відтворення, Gemini CLI не запускався.
Mockito запускається через javaagent для уникнення self-attach. Використано subclass mock maker для інтерфейсних залежностей.
У локальному середовищі без ct.sym застосовано тільки при перевірці Maven параметри
-Dmaven.compiler.release= -Dmaven.compiler.source=17 -Dmaven.compiler.target=17.
У pom.xml збережено release 17 для повного JDK.
