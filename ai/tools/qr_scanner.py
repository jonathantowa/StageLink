import ctypes
import time
import cv2
import tkinter as tk
import winsound


# 웹캠 및 QR 인식 설정
CAMERA_INDEX = 0
SCAN_INTERVAL = 0.15
DUPLICATE_DELAY = 3.0
START_DELAY = 5

# Windows 키보드 설정
VK_CONTROL = 0x11
VK_V = 0x56
VK_RETURN = 0x0D
VK_ESCAPE = 0x1B
KEYEVENTF_KEYUP = 0x0002

user32 = ctypes.windll.user32


# Windows 키보드 입력 처리
def key_down(key):
    user32.keybd_event(key, 0, 0, 0)


def key_up(key):
    user32.keybd_event(key, 0, KEYEVENTF_KEYUP, 0)


# QR 인증 문자열을 기존 입장 화면에 입력
def send_qr(root, data):

    # QR 문자열을 클립보드에 복사
    root.clipboard_clear()
    root.clipboard_append(data)
    root.update()

    # Ctrl + V
    key_down(VK_CONTROL)
    key_down(VK_V)
    key_up(VK_V)
    key_up(VK_CONTROL)

    time.sleep(0.15)

    # Enter 입력
    key_down(VK_RETURN)
    key_up(VK_RETURN)


# ESC 키 입력 확인
def escape_pressed():
    return bool(
        user32.GetAsyncKeyState(VK_ESCAPE) & 0x8000
    )


# QR 스캐너 실행
def main():

    # 클립보드 처리를 위한 숨겨진 Tkinter 창
    root = tk.Tk()
    root.withdraw()

    # 노트북 내장 웹캠 실행
    camera = cv2.VideoCapture(
        CAMERA_INDEX,
        cv2.CAP_DSHOW
    )

    if not camera.isOpened():
        camera.release()
        root.destroy()
        print("웹캠을 실행할 수 없습니다.")
        return

    camera.set(cv2.CAP_PROP_FRAME_WIDTH, 1280)
    camera.set(cv2.CAP_PROP_FRAME_HEIGHT, 720)

    detector = cv2.QRCodeDetector()

    last_data = None
    last_scan_time = 0
    last_check_time = 0
    scan_count = 0

    window_name = "StageLink QR Scanner"

    try:

        print("=" * 50)
        print("StageLink QR Scanner")
        print("=" * 50)
        print("브라우저의 입장 인증 입력란을 클릭하세요.")
        print("ESC 키를 누르면 종료됩니다.")

        # 웹캠 미리보기 창 생성
        cv2.namedWindow(
            window_name,
            cv2.WINDOW_NORMAL
        )

        cv2.resizeWindow(window_name, 480, 360)

        # 브라우저 입력란 선택 시간 제공
        start_time = time.monotonic()

        while True:

            if escape_pressed():
                break

            success, frame = camera.read()

            if not success:
                print("웹캠 영상 수신 실패")
                break

            now = time.monotonic()

            remaining = START_DELAY - (
                    now - start_time
            )

            # 시작 대기 시간 표시
            if remaining > 0:

                status = (
                    f"READY IN {remaining:.1f}s"
                )

            else:

                status = f"SCANNING | COUNT: {scan_count}"

                # 일정 간격으로 QR 인식
                if now - last_check_time >= SCAN_INTERVAL:

                    last_check_time = now

                    data, points, _ = (
                        detector.detectAndDecode(frame)
                    )

                    # QR 인식 성공
                    if data and points is not None:

                        # 동일 QR 연속 입력 방지
                        duplicate = (
                                data == last_data
                                and now - last_scan_time
                                < DUPLICATE_DELAY
                        )

                        if not duplicate:

                            send_qr(root, data)

                            last_data = data
                            last_scan_time = now
                            scan_count += 1

                            # 인식 성공 알림음
                            winsound.MessageBeep(
                                winsound.MB_OK
                            )

                            print(
                                f"[{scan_count}] "
                                "QR 인증정보 입력 완료"
                            )

                        # QR 인식 영역 표시
                        polygon = (
                            points.astype(int)
                            .reshape(-1, 1, 2)
                        )

                        cv2.polylines(
                            frame,
                            [polygon],
                            True,
                            (0, 255, 0),
                            3
                        )

            # 스캔 상태 표시
            cv2.putText(
                frame,
                status,
                (20, 40),
                cv2.FONT_HERSHEY_SIMPLEX,
                0.8,
                (0, 255, 0),
                2
            )

            cv2.imshow(window_name, frame)

            if cv2.waitKey(1) & 0xFF == 27:
                break

    except KeyboardInterrupt:
        print("사용자가 스캐너를 종료했습니다.")

    finally:

        camera.release()
        cv2.destroyAllWindows()
        root.destroy()

        print("=" * 50)
        print(f"총 QR 입력 횟수: {scan_count}")
        print("StageLink QR Scanner 종료")


if __name__ == "__main__":
    main()