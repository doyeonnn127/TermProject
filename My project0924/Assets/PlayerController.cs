using UnityEngine;

public class PlayerController : MonoBehaviour
{
    public float runSpeed = 5f;
    public float jumpForce = 10f;

    private Rigidbody2D rb;
    private Animator animator;
    private BoxCollider2D boxCollider;

    private bool isGrounded = true;
    private Vector2 originalColliderSize;
    private Vector2 slideColliderSize = new Vector2(1f, 0.5f);

    void Start()
    {
        rb = GetComponent<Rigidbody2D>();
        animator = GetComponent<Animator>();
        boxCollider = GetComponent<BoxCollider2D>();

        originalColliderSize = boxCollider.size;
    }

    void Update()
    {
        rb.linearVelocity = new Vector2(runSpeed, rb.linearVelocity.y);

        if (Input.GetKeyDown(KeyCode.Space) && isGrounded)
        {
            rb.AddForce(Vector2.up * jumpForce, ForceMode2D.Impulse);
            animator.SetBool("isJumping", true);
        }

        if (Input.GetKey(KeyCode.LeftShift))
        {
            animator.SetBool("isSliding", true);
            boxCollider.size = slideColliderSize; 
        }
        else
        {
            animator.SetBool("isSliding", false);
            boxCollider.size = originalColliderSize; 
        }
    }

    private void OnCollisionEnter2D(Collision2D collision)
    {
        if (collision.contacts.Length > 0 && collision.contacts[0].normal.y > 0.5f)
        {
            isGrounded = true;
            animator.SetBool("isJumping", false);
        }
    }

    private void OnCollisionExit2D(Collision2D collision)
    {
        if (collision.contacts.Length > 0 && collision.contacts[0].normal.y > 0.5f)
        {
            isGrounded = false;
        }
    }


}
