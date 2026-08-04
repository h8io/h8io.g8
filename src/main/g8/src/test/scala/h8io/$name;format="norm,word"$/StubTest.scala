package h8io.$name;format="norm,word"$

import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers

class StubTest extends AnyFlatSpec with Matchers {
  "Stub" should "greet by default" in {
    Stub("") shouldBe "hello"
  }

  it should "keep a greeting it was given" in {
    Stub("hi") shouldBe "hi"
  }
}
