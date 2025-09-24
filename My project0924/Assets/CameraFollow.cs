using UnityEngine;

public class CameraFollow : MonoBehaviour
{
    public Transform target;   // 따라갈 대상 (Player)
    public Vector3 offset = new Vector3(0, 0, -10); // 카메라 위치 보정
    public bool followY = false; // Y축 따라갈지 여부

    void LateUpdate()
    {
        if (target != null)
        {
            float yPos = followY ? target.position.y + offset.y : transform.position.y;

            transform.position = new Vector3(
                target.position.x + offset.x,
                yPos,
                offset.z
            );
        }
    }
}
