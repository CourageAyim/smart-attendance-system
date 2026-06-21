<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html>
<head>
    <title>USSD Simulator - Smart School Attendance System</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link href="https://fonts.googleapis.com/css2?family=Source+Serif+4:wght@600;700&family=IBM+Plex+Sans:wght@400;600;700&family=IBM+Plex+Mono:wght@500&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <style>
        .phone-shell {
            max-width: 340px;
            margin: 48px auto;
            background: var(--ink);
            border-radius: 28px;
            padding: 18px;
            box-shadow: 0 8px 24px rgba(0,0,0,0.25);
        }
        .phone-screen {
            background: #E8E4DC;
            border-radius: 12px;
            min-height: 420px;
            padding: 16px;
            display: flex;
            flex-direction: column;
            font-family: 'IBM Plex Mono', monospace;
        }
        .phone-statusbar {
            display:flex; justify-content:space-between;
            font-size: 11px; color: #6B6670; margin-bottom: 12px;
        }
        .phone-display {
            flex: 1;
            background: #fff;
            border-radius: 6px;
            padding: 12px;
            font-size: 13px;
            white-space: pre-wrap;
            color: var(--text);
            overflow-y: auto;
            margin-bottom: 12px;
            min-height: 220px;
        }
        .phone-input-row {
            display: flex;
            gap: 8px;
        }
        .phone-input-row input {
            flex: 1;
            padding: 10px;
            border-radius: 6px;
            border: 1px solid var(--line);
            font-family: 'IBM Plex Mono', monospace;
            font-size: 14px;
        }
        .phone-input-row button {
            padding: 10px 16px;
            border-radius: 6px;
            border: none;
            background: var(--ink);
            color: #fff;
            font-weight: 600;
            cursor: pointer;
        }
        .dial-row { text-align: center; margin-bottom: 12px; }
        .dial-row button {
            padding: 10px 24px;
            border-radius: 20px;
            border: none;
            background: #3A5240;
            color: #fff;
            font-weight: 600;
            cursor: pointer;
        }
        .session-ended {
            text-align: center;
            color: #6B6670;
            font-size: 12px;
            margin-top: 8px;
        }
    </style>
</head>
<body>
    <div class="container" style="max-width:500px;">
        <div class="header-bar">
            <div>
                <h1>USSD Simulator</h1>
                <p>Parent-side interaction — simulates dialing *123#</p>
            </div>
            <a href="${pageContext.request.contextPath}/login" class="btn btn-secondary">Back</a>
        </div>

        <div class="phone-shell">
            <div class="phone-screen">
                <div class="phone-statusbar">
                    <span>Parent Phone</span>
                    <span id="signal">●●●●</span>
                </div>

                <div class="phone-display" id="display">
                    Enter your phone number below, then press "Dial *123#" to check for school alerts.
                </div>

                <div id="dialArea">
                    <div class="form-group" style="margin-bottom:10px;">
                        <input type="text" id="phoneInput" placeholder="+237670000002" style="width:100%; padding:10px; border-radius:6px; border:1px solid var(--line); font-family:'IBM Plex Mono', monospace;">
                    </div>
                    <div class="dial-row">
                        <button onclick="dial()">Dial *123#</button>
                    </div>
                </div>

                <div id="replyArea" style="display:none;">
                    <div class="phone-input-row">
                        <input type="text" id="replyInput" placeholder="Enter your choice...">
                        <button onclick="sendReply()">Send</button>
                    </div>
                </div>

                <div id="endedMsg" class="session-ended" style="display:none;">
                    Session ended. Refresh to dial again.
                </div>
            </div>
        </div>

        <div class="card" style="font-size:13px; color:#6B6670;">
            <strong>Try it:</strong> use a seeded parent number such as <code>+237670000002</code>
            (FOUDA Marie's parent) after marking her LATE/ABSENT for today and running the digest.
        </div>
    </div>

    <script>
        const ctxPath = '${pageContext.request.contextPath}';
        let sessionId = 'sim-' + Date.now();
        let accumulatedText = '';
        let phoneNumber = '';

        function appendDisplay(text) {
            document.getElementById('display').textContent = text;
        }

async function callUssd(text) {
            const params = new URLSearchParams();
            params.append('sessionId', sessionId);
            params.append('phoneNumber', phoneNumber);
            params.append('text', text);

            const res = await fetch(ctxPath + '/ussd', {
                method: 'POST',
                headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
                body: params.toString()
            });
            const data = await res.json();

            appendDisplay(data.message);

            const input = document.getElementById('replyInput');
            if (data.type === 'END') {
                document.getElementById('replyArea').style.display = 'none';
                document.getElementById('dialArea').style.display = 'none';
                document.getElementById('endedMsg').style.display = 'block';
            } else {
                document.getElementById('replyArea').style.display = 'block';
                document.getElementById('dialArea').style.display = 'none';
                input.placeholder = (accumulatedText === '')
                    ? 'Type 1, 2, or 3...'
                    : 'Type your reason...';
                input.focus();
            }
        }

        function dial() {
            phoneNumber = document.getElementById('phoneInput').value.trim();
            if (!phoneNumber) { alert('Please enter a phone number.'); return; }
            sessionId = 'sim-' + Date.now();
            accumulatedText = '';
            callUssd(''); 
        }

        function sendReply() {
            const input = document.getElementById('replyInput').value.trim();
            if (!input) return;
            accumulatedText = accumulatedText ? (accumulatedText + '*' + input) : input;
            document.getElementById('replyInput').value = '';
            callUssd(accumulatedText);
        }
    </script>
</body>
</html>